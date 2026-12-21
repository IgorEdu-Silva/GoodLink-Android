package com.example.goodlink.flows;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Acesso direto ao Firebase Emulator (127.0.0.1 via "adb reverse") para preparar e conferir dados
 * nos testes instrumentados (T2). Usa o "Bearer owner" do emulador, que ignora as regras —
 * só para montar o cenário e ler o resultado; as ações do teste passam pelo app e pelas regras.
 */
final class EmulatorBackend {
    static final String PROJECT = "goodlink-ca475";
    private static final String FIRESTORE = "http://127.0.0.1:8080";
    private static final String AUTH = "http://127.0.0.1:9099";
    private static final String DOCS = FIRESTORE + "/v1/projects/" + PROJECT + "/databases/(default)/documents";

    private EmulatorBackend() {}

    static void reset() throws Exception {
        http("DELETE", FIRESTORE + "/emulator/v1/projects/" + PROJECT + "/databases/(default)/documents", null);
        http("DELETE", AUTH + "/emulator/v1/projects/" + PROJECT + "/accounts", null);
    }

    /** Cria conta de e-mail já verificada, com nome (como o cadastro do app faz), e devolve o uid. */
    static String createVerifiedUser(String email, String password, String displayName) throws Exception {
        JSONObject body = new JSONObject().put("email", email).put("password", password).put("returnSecureToken", true);
        String uid = new JSONObject(http("POST",
                AUTH + "/identitytoolkit.googleapis.com/v1/accounts:signUp?key=fake-api-key", body)).getString("localId");
        http("POST", AUTH + "/identitytoolkit.googleapis.com/v1/projects/" + PROJECT + "/accounts:update",
                new JSONObject().put("localId", uid).put("emailVerified", true).put("displayName", displayName));
        return uid;
    }

    /** Grava um documento com campos de texto/número/lista (valores String, Long ou String[]). */
    static void setDoc(String path, Object... keyValues) throws Exception {
        JSONObject fields = new JSONObject();
        for (int i = 0; i < keyValues.length; i += 2) {
            Object v = keyValues[i + 1];
            JSONObject value;
            if (v instanceof Long) {
                value = new JSONObject().put("integerValue", String.valueOf(v));
            } else if (v instanceof String[]) {
                JSONArray items = new JSONArray();
                for (String item : (String[]) v) items.put(new JSONObject().put("stringValue", item));
                value = new JSONObject().put("arrayValue", new JSONObject().put("values", items));
            } else {
                value = new JSONObject().put("stringValue", String.valueOf(v));
            }
            fields.put((String) keyValues[i], value);
        }
        JSONObject write = new JSONObject().put("update", new JSONObject()
                .put("name", "projects/" + PROJECT + "/databases/(default)/documents/" + path)
                .put("fields", fields));
        http("POST", DOCS + ":commit", new JSONObject().put("writes", new JSONArray().put(write)));
    }

    /** Se o e-mail e a senha entram (login direto no Auth do emulador). */
    static boolean canSignIn(String email, String password) {
        try {
            http("POST", AUTH + "/identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=fake-api-key",
                    new JSONObject().put("email", email).put("password", password).put("returnSecureToken", true));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** Apaga a conta direto no Auth do emulador (como se fosse excluída em outro aparelho). */
    static void deleteUser(String uid) throws Exception {
        http("POST", AUTH + "/identitytoolkit.googleapis.com/v1/projects/" + PROJECT + "/accounts:delete",
                new JSONObject().put("localId", uid));
    }

    /** Se a conta ainda existe no Auth do emulador. */
    static boolean userExists(String uid) throws Exception {
        String json = http("POST", AUTH + "/identitytoolkit.googleapis.com/v1/projects/" + PROJECT + "/accounts:lookup",
                new JSONObject().put("localId", new JSONArray().put(uid)));
        JSONArray users = json == null ? null : new JSONObject(json).optJSONArray("users");
        return users != null && users.length() > 0;
    }

    /** Campos do documento (ou null se não existe). */
    static JSONObject getFields(String path) throws Exception {
        String json = http("GET", DOCS + "/" + path, null);
        if (json == null) return null;
        return new JSONObject(json).optJSONObject("fields");
    }

    static long getLong(String path, String field) throws Exception {
        JSONObject fields = getFields(path);
        if (fields == null || !fields.has(field)) return 0L;
        return Long.parseLong(fields.getJSONObject(field).getString("integerValue"));
    }

    /** Documentos de uma coleção (vazia se não há nenhum). */
    static JSONArray list(String collection) throws Exception {
        String json = http("GET", DOCS + "/" + collection + "?pageSize=300", null);
        JSONArray docs = json == null ? null : new JSONObject(json).optJSONArray("documents");
        return docs != null ? docs : new JSONArray();
    }

    private static String http(String method, String url, JSONObject body) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestMethod(method);
        c.setRequestProperty("Authorization", "Bearer owner");
        c.setConnectTimeout(5000);
        c.setReadTimeout(10000);
        if (body != null) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json");
            try (OutputStream out = c.getOutputStream()) {
                out.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        int code = c.getResponseCode();
        if (code == 404) return null;
        InputStream in = code < 400 ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        if (in != null) {
            byte[] b = new byte[4096];
            int n;
            while ((n = in.read(b)) > 0) buf.write(b, 0, n);
        }
        String text = buf.toString("UTF-8");
        if (code >= 400) throw new IllegalStateException(method + " " + url + " -> " + code + " " + text);
        return text;
    }
}
