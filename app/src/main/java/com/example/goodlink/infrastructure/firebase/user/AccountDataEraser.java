package com.example.goodlink.infrastructure.firebase.user;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.List;

public final class AccountDataEraser {
    private static final int BATCH_LIMIT = 450;
    private static final String[] PRIVATE_SUBCOLLECTIONS = {"userFavorites", "userRatings", "userRepositories", "blockedUsers"};

    private final FirebaseFirestore db;

    public AccountDataEraser(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public Task<Void> eraseAll(@NonNull String uid) {
        return deleteOwnPostsWithComments(uid)
                .onSuccessTask(x -> deleteOwnCommentsOnOtherPosts(uid))
                .onSuccessTask(x -> removeReactions(uid))
                .onSuccessTask(x -> deleteOwnReports(uid))
                .onSuccessTask(x -> deletePrivateData(uid));
    }

    private Task<Void> deleteOwnPostsWithComments(String uid) {
        return db.collection("repository").whereEqualTo("nomeUsuario", uid).get()
                .onSuccessTask(posts -> {
                    List<Task<QuerySnapshot>> commentQueries = new ArrayList<>();
                    for (DocumentSnapshot post : posts.getDocuments()) {
                        commentQueries.add(db.collection("userComments")
                                .whereEqualTo("repositoryId", post.getId()).get());
                    }
                    return Tasks.whenAllSuccess(commentQueries).onSuccessTask(results -> {
                        List<List<DocumentReference>> groups = new ArrayList<>();
                        for (int i = 0; i < posts.size(); i++) {
                            List<DocumentReference> group = new ArrayList<>();
                            for (DocumentSnapshot c : ((QuerySnapshot) results.get(i)).getDocuments()) {
                                group.add(c.getReference());
                            }
                            group.add(posts.getDocuments().get(i).getReference());
                            groups.add(group);
                        }
                        return commitDeletesKeepingGroups(groups);
                    });
                });
    }

    private Task<Void> commitDeletesKeepingGroups(List<List<DocumentReference>> groups) {
        List<Task<Void>> commits = new ArrayList<>();
        WriteBatch batch = db.batch();
        int ops = 0;
        for (List<DocumentReference> group : groups) {
            if (ops > 0 && ops + group.size() > BATCH_LIMIT) {
                commits.add(batch.commit());
                batch = db.batch();
                ops = 0;
            }
            for (DocumentReference ref : group) batch.delete(ref);
            ops += group.size();
        }
        if (ops > 0) commits.add(batch.commit());
        return Tasks.whenAll(commits);
    }

    private Task<Void> deleteOwnCommentsOnOtherPosts(String uid) {
        return db.collection("userComments").whereEqualTo("userId", uid).get()
                .onSuccessTask(comments -> {
                    Task<Void> chain = Tasks.forResult(null);
                    for (DocumentSnapshot c : comments.getDocuments()) {
                        chain = chain.onSuccessTask(x -> deleteCommentOnOtherPost(c));
                    }
                    return chain;
                });
    }

    private Task<Void> deleteCommentOnOtherPost(DocumentSnapshot comment) {
        String postId = comment.getString("repositoryId");
        WriteBatch batch = db.batch();
        batch.delete(comment.getReference());
        if (postId == null || postId.isEmpty()) return batch.commit();
        DocumentReference post = db.collection("repository").document(postId);
        return post.get().onSuccessTask(snap -> {
            if (snap.exists()) {
                batch.update(post, "commentsCount", Math.max(0L, longOr(snap, "commentsCount") - 1L),
                        "lastCommentId", comment.getId());
            }
            return batch.commit();
        });
    }

    private Task<Void> removeReactions(String uid) {
        return removeFromList("repository", "likedBy", "likesCount", uid)
                .onSuccessTask(x -> removeFromList("userComments", "likedBy", "likesCount", uid))
                .onSuccessTask(x -> removeFromList("userComments", "dislikedBy", "dislikesCount", uid));
    }

    private Task<Void> removeFromList(String collection, String listField, String counterField, String uid) {
        return db.collection(collection).whereArrayContains(listField, uid).get()
                .onSuccessTask(docs -> {
                    List<Task<Void>> commits = new ArrayList<>();
                    WriteBatch batch = db.batch();
                    int ops = 0;
                    for (DocumentSnapshot d : docs.getDocuments()) {
                        batch.update(d.getReference(), listField, FieldValue.arrayRemove(uid),
                                counterField, Math.max(0L, longOr(d, counterField) - 1L));
                        if (++ops == BATCH_LIMIT) {
                            commits.add(batch.commit());
                            batch = db.batch();
                            ops = 0;
                        }
                    }
                    if (ops > 0) commits.add(batch.commit());
                    return Tasks.whenAll(commits);
                });
    }

    private Task<Void> deleteOwnReports(String uid) {
        return db.collection("reports").whereEqualTo("reporterId", uid).get()
                .onSuccessTask(this::deleteAll);
    }

    private Task<Void> deletePrivateData(String uid) {
        DocumentReference user = db.collection("users").document(uid);
        List<Task<Void>> subcollections = new ArrayList<>();
        for (String name : PRIVATE_SUBCOLLECTIONS) {
            subcollections.add(user.collection(name).get().onSuccessTask(this::deleteAll));
        }
        return Tasks.whenAll(subcollections).onSuccessTask(x -> {
            WriteBatch batch = db.batch();
            batch.delete(user);
            batch.delete(db.collection("publicProfiles").document(uid));
            return batch.commit();
        });
    }

    private Task<Void> deleteAll(QuerySnapshot docs) {
        List<Task<Void>> commits = new ArrayList<>();
        WriteBatch batch = db.batch();
        int ops = 0;
        for (DocumentSnapshot d : docs.getDocuments()) {
            batch.delete(d.getReference());
            if (++ops == BATCH_LIMIT) {
                commits.add(batch.commit());
                batch = db.batch();
                ops = 0;
            }
        }
        if (ops > 0) commits.add(batch.commit());
        return Tasks.whenAll(commits);
    }

    private static long longOr(DocumentSnapshot snap, String field) {
        Long value = snap.getLong(field);
        return value != null ? value : 0L;
    }
}
