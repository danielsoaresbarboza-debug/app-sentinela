package br.sentinela.ofdia;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

/** Toque num telefone do widget: abre o discador já com o número (não liga sozinho). */
public class Discar extends Activity {
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    String n = getIntent().getStringExtra("txt");
    if (n != null) { n = n.replaceAll("[^0-9+]", ""); try { startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + n)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); } catch (Exception e) {} }
    finish();
  }
}
