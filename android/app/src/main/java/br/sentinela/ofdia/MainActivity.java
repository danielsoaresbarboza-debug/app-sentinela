package br.sentinela.ofdia;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.WindowManager;
import android.webkit.GeolocationPermissions;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.OutputStream;

public class MainActivity extends Activity {
  static final String HOME = "https://danielsoaresbarboza-debug.github.io/app-sentinela/";
  static final String HOST = "danielsoaresbarboza-debug.github.io";
  WebView web;
  ValueCallback<Uri[]> fileCb;
  GeolocationPermissions.Callback geoCb; String geoOrigin;

  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    // bloqueia print e gravação de tela, e esconde o conteúdo na lista de apps recentes
    getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE);
    web = new WebView(this);
    setContentView(web);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setDatabaseEnabled(true);
    s.setGeolocationEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    s.setAllowFileAccess(false);
    s.setUserAgentString(s.getUserAgentString() + " SentinelaAPK/1");
    web.addJavascriptInterface(new Ponte(), "SentinelaAPK");
    web.setWebViewClient(new WebViewClient() {
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if ("https".equals(u.getScheme()) && HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith("/app-sentinela")) return false;
        abrirFora(u.toString());
        return true;
      }
    });
    web.setWebChromeClient(new WebChromeClient() {
      @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
        if (fileCb != null) fileCb.onReceiveValue(null);
        fileCb = cb;
        try { startActivityForResult(p.createIntent(), 7); } catch (ActivityNotFoundException e) { fileCb = null; return false; }
        return true;
      }
      @Override public void onGeolocationPermissionsShowPrompt(String origin, GeolocationPermissions.Callback cb) {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) { cb.invoke(origin, true, false); return; }
        geoCb = cb; geoOrigin = origin;
        requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 9);
      }
    });
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
      requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 3);
    Alarmes.canal(this);
    String acao = acaoDe(getIntent());
    if (acao != null) web.loadUrl(HOME + "#acao=" + acao);
    else if (b != null) web.restoreState(b); else web.loadUrl(HOME);
  }

  /** atalhos dos widgets: só ações conhecidas */
  static String acaoDe(Intent i) {
    if (i == null) return null; String a = i.getStringExtra("acao");
    if (a == null) return null;
    if (a.matches("^guia:[a-z0-9_]{1,20}$")) return a;
    for (String ok : new String[]{"alteracao","verbal","chaves","senhas","pronto","checklist","croqui","presos","guias","mensagens","relatorio","normas","procs"}) if (ok.equals(a)) return a;
    return null;
  }
  @Override protected void onNewIntent(Intent i) {
    super.onNewIntent(i); setIntent(i);
    String a = acaoDe(i);
    if (a != null && web != null) web.evaluateJavascript("window.acaoExt?acaoExt('" + a + "'):(location.hash='acao=" + a + "')", null);
  }

  void abrirFora(String url) {
    try {
      Intent i = url.startsWith("intent:") ? Intent.parseUri(url, Intent.URI_INTENT_SCHEME) : new Intent(Intent.ACTION_VIEW, Uri.parse(url));
      i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
      startActivity(i);
    } catch (Exception e) { Toast.makeText(this, "Não foi possível abrir", Toast.LENGTH_SHORT).show(); }
  }

  /** ponte para o app web: salvar arquivos (backup, agenda) e abrir links externos */
  class Ponte {
    @JavascriptInterface public void salvar(String nome, String mime, String b64) {
      try {
        byte[] d = Base64.decode(b64, Base64.DEFAULT);
        ContentValues cv = new ContentValues();
        cv.put(MediaStore.MediaColumns.DISPLAY_NAME, nome);
        cv.put(MediaStore.MediaColumns.MIME_TYPE, mime);
        Uri uri;
        if (Build.VERSION.SDK_INT >= 29) {
          cv.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Sentinela");
          uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
        } else uri = null;
        if (uri == null) throw new Exception("sem acesso");
        try (OutputStream o = getContentResolver().openOutputStream(uri)) { o.write(d); }
        runOnUiThread(() -> Toast.makeText(MainActivity.this, "Salvo em Downloads/Sentinela: " + nome, Toast.LENGTH_LONG).show());
      } catch (Exception e) { runOnUiThread(() -> Toast.makeText(MainActivity.this, "Não foi possível salvar o arquivo", Toast.LENGTH_LONG).show()); }
    }
    @JavascriptInterface public void abrir(String url) { runOnUiThread(() -> abrirFora(url)); }
    /** dados para os widgets (horários, contagens e títulos das atividades) */
    /** guias e instruções para os widgets grandes e a instrução do dia */
    @JavascriptInterface public void guias(String json) { try { Widgets.sp(MainActivity.this).edit().putString("guias", json).apply(); Widgets.atualizarTodos(MainActivity.this); } catch (Exception e) {} }
    @JavascriptInterface public void arm(String json, String exp) { try { Widgets.sp(MainActivity.this).edit().putString("arm", json).putString("armExp", exp).apply(); Widgets.atualizarTodos(MainActivity.this); } catch (Exception e) {} }
    @JavascriptInterface public void msgs(String json) { try { Widgets.sp(MainActivity.this).edit().putString("msgs", json).apply(); Widgets.atualizarTodos(MainActivity.this); } catch (Exception e) {} }
    /** lançamentos feitos pelo widget: entrega ao app e esvazia a fila */
    @JavascriptInterface public String ckFila() { String f = Widgets.sp(MainActivity.this).getString("ckfila", "[]"); Widgets.sp(MainActivity.this).edit().putString("ckfila", "[]").apply(); return f; }
    @JavascriptInterface public String fila() { String f = Widgets.sp(MainActivity.this).getString("fila", "[]"); Widgets.sp(MainActivity.this).edit().putString("fila", "[]").apply(); runOnUiThread(() -> Widgets.atualizarTodos(MainActivity.this)); return f; }
    @JavascriptInterface public void notificar(String tit, String txt) { Alarmes.avisar(MainActivity.this, tit, txt, (int) (System.currentTimeMillis() % 100000)); }
    @JavascriptInterface public void extras(String json) { try { Widgets.sp(MainActivity.this).edit().putString("extras", json).apply(); Widgets.atualizarTodos(MainActivity.this); } catch (Exception e) {} }
    @JavascriptInterface public String ordFila() { String f = Widgets.sp(MainActivity.this).getString("ordfila", "[]"); Widgets.sp(MainActivity.this).edit().putString("ordfila", "[]").apply(); return f; }
    @JavascriptInterface public void widgets(String json) { try { Widgets.salvar(MainActivity.this, json); } catch (Exception e) {} }
  }

  @Override public void onRequestPermissionsResult(int rc, String[] p, int[] g) {
    if (rc == 9 && geoCb != null) { boolean ok = g.length > 0 && g[0] == PackageManager.PERMISSION_GRANTED; geoCb.invoke(geoOrigin, ok, false); geoCb = null; }
  }
  @Override protected void onActivityResult(int rc, int res, Intent d) {
    if (rc == 7 && fileCb != null) { fileCb.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(res, d)); fileCb = null; }
  }
  @Override protected void onResume() { super.onResume(); if (web != null) web.evaluateJavascript("window.filaImport&&filaImport()", null); }
  @Override protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
  @Override public void onBackPressed() { web.evaluateJavascript("(function(){try{var d=document.querySelector('dialog[open]');if(d){closeSheet();return 1}if(typeof R!=='undefined'&&(R.sub||R.tab!=='painel')){navGo('painel');return 1}}catch(e){}return 0})()", r -> { if (!"1".equals(r)) MainActivity.super.onBackPressed(); }); }
}
