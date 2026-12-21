package com.example.goodlink.flows;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayingAtLeast;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.not;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.Manifest;
import android.content.Context;
import android.graphics.Rect;
import android.os.SystemClock;
import android.util.Log;
import android.view.InputDevice;
import android.view.MotionEvent;
import android.view.View;

import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.action.GeneralClickAction;
import androidx.test.espresso.action.GeneralLocation;
import androidx.test.espresso.action.Press;
import androidx.test.espresso.action.Tap;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.rule.GrantPermissionRule;

import com.example.goodlink.BuildConfig;
import com.example.goodlink.R;
import com.example.goodlink.feature.forum.ui.login.LoginActivity;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;

import org.hamcrest.Matcher;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TestName;
import org.junit.runner.RunWith;

import java.util.concurrent.Callable;

/**
 * T2: fluxos críticos de ponta a ponta, contra o Firebase Emulator (as regras do
 * firebase/firestore.rules valem lá também). Como rodar: ver firebase/tests/run-android-flows.sh.
 */
@RunWith(AndroidJUnit4.class)
@LargeTest
public class FluxosCriticosTest {

    private static final String TAG = "GL_TEST";
    private static final String EMAIL = "alice@teste.goodlink";
    private static final String SENHA = "senha-de-teste-123";
    private static final String POST_ID = "postDeTeste";
    private static final String TITULO = "Post de teste do emulador";
    private static final long ESPERA_MS = 15000;

    // Sem a janela de permissão do sistema (outra janela) no meio do teste e da gravação.
    @Rule public GrantPermissionRule notificacoes = GrantPermissionRule.grant(Manifest.permission.POST_NOTIFICATIONS);
    @Rule public TestName nome = new TestName();

    private ActivityScenario<LoginActivity> scenario;
    private ActivityScenario<LoginActivity> reaberto;
    private String aliceUid;
    private boolean fimMarcado;

    @Before
    public void prepararCenario() throws Exception {
        assertTrue("Rode com -Pgoodlink.useEmulator=true (testes só no Firebase Emulator)",
                BuildConfig.USE_FIREBASE_EMULATOR);
        EmulatorBackend.reset();
        aliceUid = EmulatorBackend.createVerifiedUser(EMAIL, SENHA, "Alice");
        EmulatorBackend.setDoc("users/" + aliceUid, "name", "Alice", "email", EMAIL);
        EmulatorBackend.setDoc("publicProfiles/" + aliceUid, "name", "Alice");
        EmulatorBackend.setDoc("repository/" + POST_ID,
                "titulo", TITULO, "descricao", "Publicação criada pelo teste automatizado.",
                "nomeCanal", "Canal de teste", "iframe", "https://example.com/post", "urlCanal", "",
                "categoria", "Matemática", "nomeUsuario", aliceUid, "dataPub", "21/12/2026",
                "likesCount", 0L, "commentsCount", 0L);

        FirebaseAuth.getInstance().signOut();
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        app.getSharedPreferences("MyPrefs", Context.MODE_PRIVATE).edit().clear().commit();

        scenario = ActivityScenario.launch(LoginActivity.class);
        esperar(withId(R.id.btnLogin));
        marcar("START");
    }

    @After
    public void encerrar() {
        if (!fimMarcado) marcar("END");
        if (reaberto != null) reaberto.close();
        if (scenario != null) scenario.close();
        FirebaseAuth.getInstance().signOut();
    }

    @Test
    public void loginComEmail_abreOFeed() {
        entrarComEmail();
        onView(withText(TITULO)).check(matches(isDisplayed()));
    }

    @Test
    public void publicar_criaPostDoUsuarioNoFeed() throws Exception {
        entrarComEmail();
        String novo = "Novo link do teste";
        onView(withId(R.id.floatingBtnPageCentral)).perform(click());
        esperar(withId(R.id.titleOfLink));
        pausaParaVer();
        onView(withId(R.id.titleOfLink)).perform(replaceText(novo));
        onView(withId(R.id.descriptionContent)).perform(replaceText("Descrição escrita pelo teste."));
        onView(withId(R.id.nameOfCreator)).perform(replaceText("Canal de teste"));
        onView(withId(R.id.urlFromContent)).perform(replaceText("https://example.com/novo"));
        pausaParaVer();
        onView(withId(R.id.btnSend_Form)).perform(click());
        esperar(allOf(withId(R.id.titulo_Repository), withText(novo)));

        JSONObject criado = null;
        JSONArray posts = EmulatorBackend.list("repository");
        for (int i = 0; i < posts.length(); i++) {
            JSONObject f = posts.getJSONObject(i).getJSONObject("fields");
            if (novo.equals(f.getJSONObject("titulo").getString("stringValue"))) criado = f;
        }
        assertTrue("post novo gravado", criado != null);
        assertEquals(aliceUid, criado.getJSONObject("nomeUsuario").getString("stringValue"));
    }

    @Test
    public void comentar_mostraOComentarioESomaNoContador() throws Exception {
        entrarComEmail();
        abrirPost();
        String texto = "Comentário do teste automatizado";
        onView(withId(R.id.postDetailCommentInput)).perform(replaceText(texto));
        onView(withId(R.id.postDetailCommentSend)).perform(click());
        esperar(allOf(withId(R.id.UserComment), withText(texto)));
        onView(withId(R.id.postDetailCommentInput)).check(matches(withText("")));
        esperarValor(1L, () -> EmulatorBackend.getLong("repository/" + POST_ID, "commentsCount"));

        JSONArray comentarios = EmulatorBackend.list("userComments");
        assertEquals(1, comentarios.length());
        JSONObject f = comentarios.getJSONObject(0).getJSONObject("fields");
        assertEquals(aliceUid, f.getJSONObject("userId").getString("stringValue"));
        assertEquals(POST_ID, f.getJSONObject("repositoryId").getString("stringValue"));
    }

    @Test
    public void curtir_somaUmaCurtidaComOProprioId() throws Exception {
        entrarComEmail();
        abrirPost();
        tentar(() -> onView(withId(R.id.postDetailLike)).perform(tocarParteVisivel()));
        esperarValor(1L, () -> EmulatorBackend.getLong("repository/" + POST_ID, "likesCount"));
        String likedBy = EmulatorBackend.getFields("repository/" + POST_ID).getJSONObject("likedBy").toString();
        assertTrue(likedBy.contains(aliceUid));
    }

    @Test
    public void denunciar_gravaDenunciaComQuemDenunciou() throws Exception {
        entrarComEmail();
        abrirPost();
        onView(withId(R.id.postDetailMenu)).perform(click());
        tentar(() -> onView(withText(R.string.reportar)).inRoot(isPlatformPopup()).perform(click()));
        esperar(withId(R.id.firstOption));
        pausaParaVer();
        onView(withId(R.id.firstOption)).perform(click());
        pausaParaVer();
        onView(withId(R.id.sendReport)).perform(click());
        esperarValor(1L, () -> (long) EmulatorBackend.list("reports").length());

        JSONObject f = EmulatorBackend.list("reports").getJSONObject(0).getJSONObject("fields");
        assertEquals(aliceUid, f.getJSONObject("reporterId").getString("stringValue"));
        assertEquals(POST_ID, f.getJSONObject("repositoryId").getString("stringValue"));
    }

    @Test
    public void anonimo_soLe() throws Exception {
        onView(withId(R.id.btnAnonymous)).perform(click());
        esperar(withText(TITULO));
        pausaParaVer();
        onView(withId(R.id.floatingBtnPageCentral)).check(matches(not(isEnabled())));
        abrirPost();
        onView(withId(R.id.postDetailCommentInput)).check(matches(not(isEnabled())));
        pausaParaVer();
        assertEquals(0, EmulatorBackend.list("userComments").length());
    }

    @Test
    public void sair_voltaParaOLoginSemSessao() {
        entrarComEmail();
        abrirConfiguracoes();
        onView(withId(R.id.btnLogoutConfig)).perform(rolarAte(), click());
        esperar(withId(R.id.btnLogin));
        pausaParaVer();
        assertNull(FirebaseAuth.getInstance().getCurrentUser());
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertFalse(new com.example.goodlink.infrastructure.session.LoginStateStorage(app).isLoggedIn());
    }

    @Test
    public void excluirConta_apagaOsDadosEALogin() throws Exception {
        String bob = "uidDoBob";
        String postBob = "postDoBob";
        // Post da Alice com comentário do Bob; post do Bob com comentário e curtida da Alice.
        EmulatorBackend.setDoc("repository/" + POST_ID,
                "titulo", TITULO, "descricao", "Publicação criada pelo teste automatizado.",
                "nomeCanal", "Canal de teste", "iframe", "https://example.com/post", "urlCanal", "",
                "categoria", "Matemática", "nomeUsuario", aliceUid, "dataPub", "21/12/2026",
                "likesCount", 0L, "commentsCount", 1L, "lastCommentId", "comentarioDoBob");
        EmulatorBackend.setDoc("userComments/comentarioDoBob", "repositoryId", POST_ID, "userId", bob,
                "userName", "Bob", "commentText", "Comentário do Bob");
        EmulatorBackend.setDoc("users/" + bob, "name", "Bob");
        EmulatorBackend.setDoc("repository/" + postBob,
                "titulo", "Post do Bob", "descricao", "Publicação do Bob.",
                "nomeCanal", "Canal do Bob", "iframe", "https://example.com/bob", "urlCanal", "",
                "categoria", "Matemática", "nomeUsuario", bob, "dataPub", "21/12/2026", "likesCount", 1L, "likedBy", new String[]{aliceUid},
                "commentsCount", 1L, "lastCommentId", "comentarioDaAlice");
        EmulatorBackend.setDoc("userComments/comentarioDaAlice", "repositoryId", postBob, "userId", aliceUid,
                "userName", "Alice", "commentText", "Comentário da Alice");
        EmulatorBackend.setDoc("reports/denunciaDaAlice", "reporterId", aliceUid, "repositoryId", postBob, "reason", "spam");
        EmulatorBackend.setDoc("users/" + aliceUid + "/userFavorites/" + postBob, "repositoryId", postBob);

        entrarComEmail();
        abrirConfiguracoes();
        onView(withId(R.id.text_config_account)).perform(rolarAte(), click());
        esperar(withId(R.id.deleteAccount));
        pausaParaVer();
        onView(withId(R.id.deleteAccount)).perform(rolarAte(), click());
        esperar(withText(R.string.confirmar_exclusao_mensagem));
        pausaParaVer();
        // Depois da exclusão o app fecha e o aparelho mostraria a tela inicial: a gravação para aqui.
        marcar("END");
        fimMarcado = true;
        onView(withText(R.string.excluir)).inRoot(isDialog()).perform(click());

        esperarAte(() -> !EmulatorBackend.userExists(aliceUid));
        assertNull(EmulatorBackend.getFields("users/" + aliceUid));
        assertNull(EmulatorBackend.getFields("publicProfiles/" + aliceUid));
        assertNull(EmulatorBackend.getFields("users/" + aliceUid + "/userFavorites/" + postBob));
        assertNull(EmulatorBackend.getFields("repository/" + POST_ID));
        assertNull(EmulatorBackend.getFields("userComments/comentarioDoBob"));
        assertNull(EmulatorBackend.getFields("userComments/comentarioDaAlice"));
        assertEquals(0, EmulatorBackend.list("reports").length());
        assertEquals(0L, EmulatorBackend.getLong("repository/" + postBob, "commentsCount"));
        assertEquals(0L, EmulatorBackend.getLong("repository/" + postBob, "likesCount"));
        JSONObject likedBy = EmulatorBackend.getFields("repository/" + postBob).optJSONObject("likedBy");
        assertFalse(likedBy != null && likedBy.toString().contains(aliceUid));
        assertTrue("os dados do Bob continuam", EmulatorBackend.getFields("users/" + bob) != null);
    }

    @Test
    public void trocarSenha_confereASenhaAtualSoAoConfirmar() throws Exception {
        String nova = "Nova-Senha-De-Teste-456";
        entrarComEmail();
        abrirConfiguracoes();
        onView(withId(R.id.text_config_account)).perform(rolarAte(), click());
        esperar(withId(R.id.accountPassword));
        pausaParaVer();
        onView(withId(R.id.accountPassword)).perform(click());
        esperar(withId(R.id.inputCurrentPassword));
        pausaParaVer();

        // Nova senha fora da política (SEC-12): o app recusa antes de falar com o Firebase.
        onView(withId(R.id.inputCurrentPassword)).perform(replaceText(SENHA));
        onView(withId(R.id.inputNewPassword)).perform(replaceText("senhafraca12"));
        pausaParaVer();
        onView(withId(R.id.btnConfirmAccountResetPassword)).perform(click());
        pausaParaVer();
        onView(withId(R.id.inputCurrentPassword)).check(matches(isDisplayed()));
        assertTrue("senha antiga continua valendo", EmulatorBackend.canSignIn(EMAIL, SENHA));

        // Senha atual errada: nada muda e a tela continua aberta.
        onView(withId(R.id.inputCurrentPassword)).perform(replaceText("senha-errada-000"));
        onView(withId(R.id.inputNewPassword)).perform(replaceText(nova));
        pausaParaVer();
        onView(withId(R.id.btnConfirmAccountResetPassword)).perform(click());
        esperar(allOf(withId(R.id.btnConfirmAccountResetPassword), isEnabled()));
        pausaParaVer();
        assertTrue("senha antiga continua valendo", EmulatorBackend.canSignIn(EMAIL, SENHA));

        // Senha atual certa: troca e volta para a tela da conta.
        onView(withId(R.id.inputCurrentPassword)).perform(replaceText(SENHA));
        pausaParaVer();
        onView(withId(R.id.btnConfirmAccountResetPassword)).perform(click());
        esperar(withId(R.id.deleteAccount));
        pausaParaVer();
        assertTrue("nova senha entra", EmulatorBackend.canSignIn(EMAIL, nova));
        assertFalse("senha antiga não entra mais", EmulatorBackend.canSignIn(EMAIL, SENHA));
    }

    @Test
    public void marcaDeLogadoSemUsuario_ficaNoLogin() throws Exception {
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        com.example.goodlink.infrastructure.session.LoginStateStorage marca =
                new com.example.goodlink.infrastructure.session.LoginStateStorage(app);
        marca.setLogin(true); // sobra de sessão: marca "logado" sem usuário no Firebase
        pausaParaVer();
        reaberto = ActivityScenario.launch(LoginActivity.class);
        esperarAte(() -> !marca.isLoggedIn());
        pausaParaVer();
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
    }

    @Test
    public void contaApagadaEmOutroAparelho_ficaNoLogin() throws Exception {
        entrarComEmail();
        Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
        com.example.goodlink.infrastructure.session.LoginStateStorage marca =
                new com.example.goodlink.infrastructure.session.LoginStateStorage(app);
        assertTrue("manter conectado marcado", marca.isLoggedIn());
        EmulatorBackend.deleteUser(aliceUid);
        reaberto = ActivityScenario.launch(LoginActivity.class);
        esperarAte(() -> !marca.isLoggedIn());
        pausaParaVer();
        onView(withId(R.id.btnLogin)).check(matches(isDisplayed()));
        assertNull(FirebaseAuth.getInstance().getCurrentUser());
    }

    @Test
    public void voltarAoTopo_peloBotaoEPeloSegundoToqueNaCasinha() throws Exception {
        // Feed longo: o post do setup ("postDeTeste") e mais 12, para ter o que rolar.
        for (int i = 1; i <= 12; i++) {
            String n = String.format(java.util.Locale.ROOT, "%02d", i);
            EmulatorBackend.setDoc("repository/postExtra" + n,
                    "titulo", "Post extra " + n, "descricao", "Card para testar a rolagem.",
                    "nomeCanal", "Canal de teste", "iframe", "https://example.com/" + n, "urlCanal", "",
                    "categoria", "Matemática", "nomeUsuario", aliceUid, "dataPub", "21/12/2026",
                    "likesCount", 0L, "commentsCount", 0L);
        }
        entrarComEmail();
        onView(withId(R.id.floatingBtnScrollTop)).check(matches(not(isDisplayed())));

        // 1) Rola até o último card: aparece a setinha à esquerda; tocar nela volta ao topo.
        onView(withId(R.id.viewRepository)).perform(rolarFeedAteOFim());
        esperar(withId(R.id.floatingBtnScrollTop));
        pausaParaVer();
        onView(withId(R.id.floatingBtnScrollTop)).perform(click());
        esperar(withText(TITULO));
        esperarSumir(withId(R.id.floatingBtnScrollTop));
        pausaParaVer();

        // 2) Rola de novo e toca outra vez na casinha (aba já aberta): também volta ao topo.
        onView(withId(R.id.viewRepository)).perform(rolarFeedAteOFim());
        esperar(withId(R.id.floatingBtnScrollTop));
        pausaParaVer();
        onView(withId(R.id.tabLayoutInfo)).perform(selecionarAba(0));
        esperar(withText(TITULO));
        esperarSumir(withId(R.id.floatingBtnScrollTop));
        pausaParaVer();
    }

    // ---------- Passos ----------

    private void entrarComEmail() {
        onView(withId(R.id.editTextEmail)).perform(replaceText(EMAIL));
        onView(withId(R.id.editTextPassword)).perform(replaceText(SENHA));
        pausaParaVer();
        onView(withId(R.id.btnLogin)).perform(click());
        esperar(withText(TITULO));
        pausaParaVer();
    }

    private void abrirPost() {
        onView(withText(TITULO)).perform(click());
        esperar(withId(R.id.postDetailCommentInput));
        pausaParaVer();
    }

    /** Rola a lista do feed até o último card (rolagem suave, como o dedo faria). */
    private static ViewAction rolarFeedAteOFim() {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() { return isDisplayed(); }
            @Override public String getDescription() { return "rolar o feed até o fim"; }
            @Override public void perform(UiController uiController, View view) {
                androidx.recyclerview.widget.RecyclerView rv = (androidx.recyclerview.widget.RecyclerView) view;
                rv.smoothScrollToPosition(rv.getAdapter().getItemCount() - 1);
                uiController.loopMainThreadForAtLeast(2500);
            }
        };
    }

    private static void esperarSumir(Matcher<View> matcher) {
        long fim = SystemClock.uptimeMillis() + ESPERA_MS;
        while (true) {
            try {
                onView(matcher).check(matches(not(isDisplayed())));
                return;
            } catch (Throwable t) {
                if (SystemClock.uptimeMillis() > fim) throw t;
                SystemClock.sleep(250);
            }
        }
    }

    private void abrirConfiguracoes() {
        onView(withId(R.id.tabLayoutInfo)).perform(selecionarAba(1));
        esperar(withId(R.id.btnLogoutConfig));
        pausaParaVer();
    }

    /** As abas só têm ícone (sem texto para o withText): seleciona pela posição. */
    private static ViewAction selecionarAba(int posicao) {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() { return isDisplayed(); }
            @Override public String getDescription() { return "selecionar a aba " + posicao; }
            @Override public void perform(UiController uiController, View view) {
                TabLayout.Tab tab = ((TabLayout) view).getTabAt(posicao);
                if (tab != null) tab.select();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /** Rola o NestedScrollView até a view (o scrollTo() do Espresso não trata NestedScrollView). */
    private static ViewAction rolarAte() {
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() { return withEffectiveVisibility(ViewMatchers.Visibility.VISIBLE); }
            @Override public String getDescription() { return "rolar até a view"; }
            @Override public void perform(UiController uiController, View view) {
                Rect r = new Rect();
                view.getDrawingRect(r);
                view.requestRectangleOnScreen(r, true);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /**
     * Toque real no centro da parte visível. O botão de curtir fica um pouco cortado de propósito
     * (margem negativa para alinhar o ícone), abaixo dos 90% visíveis que o click() padrão exige.
     */
    private static ViewAction tocarParteVisivel() {
        ViewAction toque = new GeneralClickAction(Tap.SINGLE, GeneralLocation.VISIBLE_CENTER, Press.FINGER,
                InputDevice.SOURCE_UNKNOWN, MotionEvent.BUTTON_PRIMARY);
        return new ViewAction() {
            @Override public Matcher<View> getConstraints() { return isDisplayingAtLeast(50); }
            @Override public String getDescription() { return "toque no centro da parte visível"; }
            @Override public void perform(UiController uiController, View view) { toque.perform(uiController, view); }
        };
    }

    // ---------- Esperas (o Espresso não espera o Firestore sozinho) ----------

    private static void esperar(Matcher<View> matcher) {
        long fim = SystemClock.uptimeMillis() + ESPERA_MS;
        while (true) {
            try {
                onView(matcher).check(matches(isDisplayed()));
                return;
            } catch (Throwable t) {
                if (SystemClock.uptimeMillis() > fim) throw t;
                SystemClock.sleep(250);
            }
        }
    }

    /** Repete a ação enquanto a tela ainda está se ajustando (lista atualizando, menu abrindo). */
    private static void tentar(Runnable acao) {
        long fim = SystemClock.uptimeMillis() + ESPERA_MS;
        while (true) {
            try {
                acao.run();
                return;
            } catch (RuntimeException | AssertionError e) {
                if (SystemClock.uptimeMillis() > fim) throw e;
                SystemClock.sleep(300);
            }
        }
    }

    private static void esperarValor(long esperado, Callable<Long> leitura) throws Exception {
        long fim = SystemClock.uptimeMillis() + ESPERA_MS;
        long atual = leitura.call();
        while (atual != esperado && SystemClock.uptimeMillis() < fim) {
            SystemClock.sleep(300);
            atual = leitura.call();
        }
        assertEquals(esperado, atual);
    }

    private static void esperarAte(Callable<Boolean> condicao) throws Exception {
        long fim = SystemClock.uptimeMillis() + ESPERA_MS;
        while (!condicao.call()) {
            if (SystemClock.uptimeMillis() > fim) throw new AssertionError("condição não ocorreu a tempo");
            SystemClock.sleep(300);
        }
    }

    // ---------- Gravação (só com -e record true) ----------

    private static boolean gravando() {
        return "true".equals(InstrumentationRegistry.getArguments().getString("record"));
    }

    /**
     * Espera a transição de tela/diálogo terminar antes do próximo toque (o Espresso calcula a posição
     * pelo layout final; com a janela ainda deslizando, o toque cairia em outro lugar). Sem mexer nas
     * animações do aparelho. Gravando, a pausa é maior para dar tempo de ver cada passo no vídeo.
     */
    private static void pausaParaVer() {
        SystemClock.sleep(gravando() ? 1500 : 1000);
    }

    /** Marcas no logcat para o script de gravação começar e parar só com o app na tela. */
    private void marcar(String fase) {
        if (!gravando()) return;
        if ("END".equals(fase)) SystemClock.sleep(2000); // mostra o resultado final no vídeo
        Log.i(TAG, fase + " " + nome.getMethodName());
        // START: tempo para a gravação começar; END: tempo para ela parar antes de a tela fechar.
        SystemClock.sleep("START".equals(fase) ? 2500 : 6000);
    }
}
