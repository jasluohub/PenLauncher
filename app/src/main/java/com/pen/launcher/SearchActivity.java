package com.pen.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.net.URLEncoder;

public class SearchActivity extends Activity {

    private WebView web;
    private EditText kw;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        kw = (EditText) findViewById(R.id.edit_keyword);
        web = (WebView) findViewById(R.id.webview);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setBuiltInZoomControls(true);
        s.setDisplayZoomControls(false);
        s.setTextZoom(130);
        // 不向网页暴露任何本地 Java 对象
        web.setWebViewClient(new WebViewClient());

        Button go = (Button) findViewById(R.id.btn_go);
        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doSearch();
            }
        });

        Button back = (Button) findViewById(R.id.btn_back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // 无网络时只显示错误页，不影响主页和其他按钮
        web.loadUrl("https://www.bing.com/");
    }

    private void doSearch() {
        String word = kw.getText().toString().trim();
        if (word.length() == 0) {
            Toast.makeText(this, "先输入关键词", Toast.LENGTH_SHORT).show();
            return;
        }
        String q = word;
        try {
            q = URLEncoder.encode(word, "UTF-8");
        } catch (Exception ignored) {
        }
        try {
            web.loadUrl("https://www.bing.com/search?q=" + q);
        } catch (Exception e) {
            Toast.makeText(this, "加载失败，可能没联网", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (web != null && web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
