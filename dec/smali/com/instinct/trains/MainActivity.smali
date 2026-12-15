.class public Lcom/instinct/trains/MainActivity;
.super Landroid/app/Activity;
.source "MainActivity.java"


# instance fields
.field private web:Landroid/webkit/WebView;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 12
    invoke-direct {p0}, Landroid/app/Activity;-><init>()V

    return-void
.end method


# virtual methods
.method public onBackPressed()V
    .locals 1

    .line 49
    iget-object v0, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/webkit/WebView;->canGoBack()Z

    move-result v0

    if-eqz v0, :cond_0

    iget-object v0, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {v0}, Landroid/webkit/WebView;->goBack()V

    return-void

    .line 50
    :cond_0
    invoke-super {p0}, Landroid/app/Activity;->onBackPressed()V

    .line 51
    return-void
.end method

.method protected onCreate(Landroid/os/Bundle;)V
    .locals 5

    .line 17
    const-string v0, "android.permission.POST_NOTIFICATIONS"

    invoke-super {p0, p1}, Landroid/app/Activity;->onCreate(Landroid/os/Bundle;)V

    .line 18
    invoke-virtual {p0}, Lcom/instinct/trains/MainActivity;->getWindow()Landroid/view/Window;

    move-result-object p1

    invoke-virtual {p1}, Landroid/view/Window;->getDecorView()Landroid/view/View;

    move-result-object p1

    const/16 v1, 0x504

    invoke-virtual {p1, v1}, Landroid/view/View;->setSystemUiVisibility(I)V

    .line 22
    new-instance p1, Landroid/webkit/WebView;

    invoke-direct {p1, p0}, Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V

    iput-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    .line 23
    const/4 v1, 0x0

    invoke-virtual {p1, v1}, Landroid/webkit/WebView;->setFitsSystemWindows(Z)V

    .line 24
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {p1}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;

    move-result-object p1

    .line 25
    const/4 v2, 0x1

    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V

    .line 26
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setDomStorageEnabled(Z)V

    .line 27
    invoke-virtual {p1, v2}, Landroid/webkit/WebSettings;->setAllowFileAccess(Z)V

    .line 28
    invoke-virtual {p1, v1}, Landroid/webkit/WebSettings;->setUseWideViewPort(Z)V

    .line 29
    invoke-virtual {p1, v1}, Landroid/webkit/WebSettings;->setLoadWithOverviewMode(Z)V

    .line 30
    const/16 v3, 0x64

    invoke-virtual {p1, v3}, Landroid/webkit/WebSettings;->setTextZoom(I)V

    .line 31
    invoke-virtual {p1, v1}, Landroid/webkit/WebSettings;->setSupportZoom(Z)V

    .line 32
    invoke-virtual {p1, v1}, Landroid/webkit/WebSettings;->setBuiltInZoomControls(Z)V

    .line 33
    invoke-virtual {p1, v1}, Landroid/webkit/WebSettings;->setDisplayZoomControls(Z)V

    .line 34
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    const v3, -0xf8f6f3

    invoke-virtual {p1, v3}, Landroid/webkit/WebView;->setBackgroundColor(I)V

    .line 35
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v3, Lcom/instinct/trains/Bridge;

    invoke-direct {v3, p0}, Lcom/instinct/trains/Bridge;-><init>(Lcom/instinct/trains/MainActivity;)V

    const-string v4, "AndroidAlarm"

    invoke-virtual {p1, v3, v4}, Landroid/webkit/WebView;->addJavascriptInterface(Ljava/lang/Object;Ljava/lang/String;)V

    .line 36
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    new-instance v3, Landroid/webkit/WebViewClient;

    invoke-direct {v3}, Landroid/webkit/WebViewClient;-><init>()V

    invoke-virtual {p1, v3}, Landroid/webkit/WebView;->setWebViewClient(Landroid/webkit/WebViewClient;)V

    .line 37
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    const-string v3, "file:///android_asset/trains.html"

    invoke-virtual {p1, v3}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V

    .line 38
    iget-object p1, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    invoke-virtual {p0, p1}, Lcom/instinct/trains/MainActivity;->setContentView(Landroid/view/View;)V

    .line 40
    :try_start_0
    sget p1, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 v3, 0x21

    if-lt p1, v3, :cond_0

    .line 41
    invoke-virtual {p0, v0}, Lcom/instinct/trains/MainActivity;->checkSelfPermission(Ljava/lang/String;)I

    move-result p1

    if-eqz p1, :cond_0

    .line 42
    new-array p1, v2, [Ljava/lang/String;

    aput-object v0, p1, v1

    const/4 v0, 0x7

    invoke-virtual {p0, p1, v0}, Lcom/instinct/trains/MainActivity;->requestPermissions([Ljava/lang/String;I)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    goto :goto_0

    .line 44
    :catchall_0
    move-exception p1

    :cond_0
    :goto_0
    nop

    .line 45
    return-void
.end method

.method protected onDestroy()V
    .locals 1

    .line 55
    iget-object v0, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    if-eqz v0, :cond_0

    invoke-virtual {v0}, Landroid/webkit/WebView;->destroy()V

    const/4 v0, 0x0

    iput-object v0, p0, Lcom/instinct/trains/MainActivity;->web:Landroid/webkit/WebView;

    .line 56
    :cond_0
    invoke-super {p0}, Landroid/app/Activity;->onDestroy()V

    .line 57
    return-void
.end method
