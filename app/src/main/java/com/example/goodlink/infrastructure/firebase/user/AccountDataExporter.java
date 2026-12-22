package com.example.goodlink.infrastructure.firebase.user;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserInfo;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

public final class AccountDataExporter {
    private static final String[] PRIVATE_SUBCOLLECTIONS =
            {"userFavorites", "userRatings", "userRepositories", BlockedUsers.SUBCOLLECTION};

    private final FirebaseFirestore db;

    public AccountDataExporter(@NonNull FirebaseFirestore db) {
        this.db = db;
    }

    @NonNull
    public Task<String> export(@NonNull FirebaseUser user) {
        String uid = user.getUid();
        DocumentReference userDoc = db.collection("users").document(uid);

        List<Task<?>> reads = new ArrayList<>();
        Task<DocumentSnapshot> profile = userDoc.get();
        Task<DocumentSnapshot> publicProfile = db.collection("publicProfiles").document(uid).get();
        Task<QuerySnapshot> posts = db.collection("repository").whereEqualTo("nomeUsuario", uid).get();
        Task<QuerySnapshot> comments = db.collection("userComments").whereEqualTo("userId", uid).get();
        Task<QuerySnapshot> likedPosts = db.collection("repository").whereArrayContains("likedBy", uid).get();
        Task<QuerySnapshot> reports = db.collection("reports").whereEqualTo("reporterId", uid).get();
        reads.add(profile);
        reads.add(publicProfile);
        reads.add(posts);
        reads.add(comments);
        reads.add(likedPosts);
        reads.add(reports);
        List<Task<QuerySnapshot>> subcollections = new ArrayList<>();
        for (String name : PRIVATE_SUBCOLLECTIONS) {
            Task<QuerySnapshot> t = userDoc.collection(name).get();
            subcollections.add(t);
            reads.add(t);
        }

        return Tasks.whenAllSuccess(reads).continueWith(done -> {
            if (!done.isSuccessful()) throw done.getException() != null ? done.getException() : new Exception("Falha ao ler os dados");
            JSONObject root = new JSONObject();
            root.put("exportadoEm", iso(new Date()));
            root.put("app", "GoodLink");
            root.put("conta", account(user));
            root.put("perfil", profile.getResult().exists() ? toJson(profile.getResult().getData()) : JSONObject.NULL);
            root.put("perfilPublico", publicProfile.getResult().exists() ? toJson(publicProfile.getResult().getData()) : JSONObject.NULL);
            root.put("publicacoes", docs(posts.getResult()));
            root.put("comentarios", docs(comments.getResult()));
            JSONArray liked = new JSONArray();
            for (DocumentSnapshot d : likedPosts.getResult().getDocuments()) {
                JSONObject o = new JSONObject();
                o.put("id", d.getId());
                o.put("titulo", d.getString("title") != null ? d.getString("title") : JSONObject.NULL);
                liked.put(o);
            }
            root.put("publicacoesCurtidas", liked);
            root.put("denuncias", docs(reports.getResult()));
            JSONObject privateLists = new JSONObject();
            for (int i = 0; i < PRIVATE_SUBCOLLECTIONS.length; i++) {
                privateLists.put(PRIVATE_SUBCOLLECTIONS[i], docs(subcollections.get(i).getResult()));
            }
            root.put("listasPrivadas", privateLists);
            return root.toString(2);
        });
    }

    private static JSONObject account(FirebaseUser user) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("uid", user.getUid());
        o.put("email", user.getEmail() != null ? user.getEmail() : JSONObject.NULL);
        o.put("nome", user.getDisplayName() != null ? user.getDisplayName() : JSONObject.NULL);
        o.put("emailVerificado", user.isEmailVerified());
        if (user.getMetadata() != null) {
            o.put("criadaEm", iso(new Date(user.getMetadata().getCreationTimestamp())));
            o.put("ultimoLogin", iso(new Date(user.getMetadata().getLastSignInTimestamp())));
        }
        JSONArray providers = new JSONArray();
        for (UserInfo info : user.getProviderData()) {
            if (!"firebase".equals(info.getProviderId())) providers.put(info.getProviderId());
        }
        o.put("formasDeEntrar", providers);
        return o;
    }

    private static JSONArray docs(QuerySnapshot snapshot) throws JSONException {
        JSONArray array = new JSONArray();
        for (DocumentSnapshot d : snapshot.getDocuments()) {
            JSONObject o = toJson(d.getData());
            o.put("id", d.getId());
            array.put(o);
        }
        return array;
    }

    private static JSONObject toJson(Map<String, Object> map) throws JSONException {
        JSONObject o = new JSONObject();
        if (map == null) return o;
        for (Map.Entry<String, Object> e : map.entrySet()) o.put(e.getKey(), value(e.getValue()));
        return o;
    }

    @SuppressWarnings("unchecked")
    private static Object value(Object v) throws JSONException {
        if (v == null) return JSONObject.NULL;
        if (v instanceof Timestamp) return iso(((Timestamp) v).toDate());
        if (v instanceof Date) return iso((Date) v);
        if (v instanceof DocumentReference) return ((DocumentReference) v).getPath();
        if (v instanceof Map) return toJson((Map<String, Object>) v);
        if (v instanceof List) {
            JSONArray a = new JSONArray();
            for (Object item : (List<Object>) v) a.put(value(item));
            return a;
        }
        if (v instanceof Number || v instanceof Boolean || v instanceof String) return v;
        return String.valueOf(v);
    }

    private static String iso(Date date) {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return f.format(date);
    }
}
