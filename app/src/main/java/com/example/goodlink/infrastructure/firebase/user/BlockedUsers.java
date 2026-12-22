package com.example.goodlink.infrastructure.firebase.user;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class BlockedUsers {
    public static final String SUBCOLLECTION = "blockedUsers";

    public static final class Entry {
        public final String uid;
        public final String name;

        Entry(String uid, String name) {
            this.uid = uid;
            this.name = name;
        }
    }

    private static final Map<String, String> blocked = new LinkedHashMap<>();
    @Nullable private static String loadedFor;
    private static int version;

    private BlockedUsers() {}

    @Nullable
    private static String currentUid() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        return user == null || user.isAnonymous() ? null : user.getUid();
    }

    private static CollectionReference collection(String uid) {
        return FirebaseFirestore.getInstance().collection("users").document(uid).collection(SUBCOLLECTION);
    }

    @NonNull
    public static synchronized Task<Void> ensureLoaded() {
        String uid = currentUid();
        if (uid == null) {
            clear();
            return Tasks.forResult(null);
        }
        if (uid.equals(loadedFor)) return Tasks.forResult(null);
        return collection(uid).get().continueWith(task -> {
            synchronized (BlockedUsers.class) {
                blocked.clear();
                if (task.isSuccessful() && task.getResult() != null) {
                    for (DocumentSnapshot doc : task.getResult().getDocuments()) {
                        String name = doc.getString("name");
                        blocked.put(doc.getId(), name == null ? "" : name);
                    }
                    loadedFor = uid;
                }
                version++;
            }
            return null;
        });
    }

    public static synchronized boolean isBlocked(@Nullable String uid) {
        return uid != null && blocked.containsKey(uid);
    }

    public static synchronized int version() {
        return version;
    }

    @NonNull
    public static synchronized List<Entry> list() {
        List<Entry> entries = new ArrayList<>();
        for (Map.Entry<String, String> e : blocked.entrySet()) entries.add(new Entry(e.getKey(), e.getValue()));
        return entries;
    }

    public static boolean canBlock(@Nullable String targetUid) {
        String uid = currentUid();
        return uid != null && targetUid != null && !targetUid.trim().isEmpty() && !uid.equals(targetUid);
    }

    @NonNull
    public static Task<Void> block(@NonNull String targetUid, @NonNull String name) {
        String uid = currentUid();
        if (!canBlock(targetUid)) return Tasks.forException(new IllegalStateException("Não é possível bloquear"));
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("blockedAt", FieldValue.serverTimestamp());
        return collection(uid).document(targetUid).set(data).addOnSuccessListener(x -> {
            synchronized (BlockedUsers.class) {
                blocked.put(targetUid, name);
                version++;
            }
        });
    }

    @NonNull
    public static Task<Void> unblock(@NonNull String targetUid) {
        String uid = currentUid();
        if (uid == null) return Tasks.forException(new IllegalStateException("Sem conta"));
        return collection(uid).document(targetUid).delete().addOnSuccessListener(x -> {
            synchronized (BlockedUsers.class) {
                blocked.remove(targetUid);
                version++;
            }
        });
    }

    public static synchronized void clear() {
        if (loadedFor == null && blocked.isEmpty()) return;
        blocked.clear();
        loadedFor = null;
        version++;
    }
}
