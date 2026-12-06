package br.sentinela.ofdia;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

/** Toque numa mensagem do widget: copia o texto (e, se pedido, abre o WhatsApp com ele). */
public class Copiar extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    String t = getIntent().getStringExtra("txt");
    if (t != null && !t.isEmpty()) {
      try { ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Mensagem", t)); Toast.makeText(this, "Mensagem copiada — é só colar no WhatsApp", Toast.LENGTH_SHORT).show(); }
      catch (Exception e) { Toast.makeText(this, "Não foi possível copiar", Toast.LENGTH_SHORT).show(); }
    }
    finish();
  }
}
