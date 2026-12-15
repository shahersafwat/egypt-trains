.class public Lcom/instinct/trains/Bridge;
.super Ljava/lang/Object;
.source "Bridge.java"


# instance fields
.field private final act:Lcom/instinct/trains/MainActivity;


# direct methods
.method constructor <init>(Lcom/instinct/trains/MainActivity;)V
    .locals 0

    .line 13
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    return-void
.end method

.method private pi(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/app/PendingIntent;
    .locals 4

    .line 16
    iget-object v0, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    invoke-virtual {v0}, Lcom/instinct/trains/MainActivity;->getApplicationContext()Landroid/content/Context;

    move-result-object v0

    .line 17
    new-instance v1, Landroid/content/Intent;

    const-class v2, Lcom/instinct/trains/AlarmReceiver;

    invoke-direct {v1, v0, v2}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 18
    const-string v2, ""

    if-nez p2, :cond_0

    move-object p2, v2

    :cond_0
    const-string v3, "title"

    invoke-virtual {v1, v3, p2}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 19
    if-nez p3, :cond_1

    move-object p3, v2

    :cond_1
    const-string p2, "body"

    invoke-virtual {v1, p2, p3}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 20
    new-instance p2, Ljava/lang/StringBuilder;

    invoke-direct {p2}, Ljava/lang/StringBuilder;-><init>()V

    const-string p3, "trainsalarm://"

    invoke-virtual {p2, p3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p2

    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p2

    invoke-static {p2}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p2

    invoke-virtual {v1, p2}, Landroid/content/Intent;->setData(Landroid/net/Uri;)Landroid/content/Intent;

    .line 21
    nop

    .line 22
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    const/16 p3, 0x17

    if-lt p2, p3, :cond_2

    const/high16 p2, 0xc000000

    goto :goto_0

    :cond_2
    const/high16 p2, 0x8000000

    .line 23
    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->hashCode()I

    move-result p1

    invoke-static {v0, p1, v1, p2}, Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;

    move-result-object p1

    return-object p1
.end method


.method public openUrlPkg(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    invoke-static {v0, p1, p2}, Lcom/instinct/trains/ShareKit;->openUrlPkg(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Z

    move-result v0

    return v0
.end method

.method public shareApkDirect(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 2
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    iget-object v0, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    invoke-static {v0, p1, p2}, Lcom/instinct/trains/ShareKit;->shareApk(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    return-object v0
.end method

# virtual methods
.method public available()Z
    .locals 1
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 55
    const/4 v0, 0x1

    return v0
.end method

.method public cancel(Ljava/lang/String;)Z
    .locals 3
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 45
    const-string v0, ""

    :try_start_0
    iget-object v1, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    invoke-virtual {v1}, Lcom/instinct/trains/MainActivity;->getApplicationContext()Landroid/content/Context;

    move-result-object v1

    .line 46
    const-string v2, "alarm"

    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/AlarmManager;

    .line 47
    invoke-direct {p0, p1, v0, v0}, Lcom/instinct/trains/Bridge;->pi(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/app/PendingIntent;

    move-result-object p1

    .line 48
    invoke-virtual {v1, p1}, Landroid/app/AlarmManager;->cancel(Landroid/app/PendingIntent;)V

    .line 49
    invoke-virtual {p1}, Landroid/app/PendingIntent;->cancel()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 50
    const/4 p1, 0x1

    return p1

    .line 51
    :catchall_0
    move-exception p1

    const/4 p1, 0x0

    return p1
.end method

.method public set(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;J)Z
    .locals 3
    .annotation runtime Landroid/webkit/JavascriptInterface;
    .end annotation

    .line 29
    const/4 v0, 0x0

    :try_start_0
    iget-object v1, p0, Lcom/instinct/trains/Bridge;->act:Lcom/instinct/trains/MainActivity;

    invoke-virtual {v1}, Lcom/instinct/trains/MainActivity;->getApplicationContext()Landroid/content/Context;

    move-result-object v1

    .line 30
    const-string v2, "alarm"

    invoke-virtual {v1, v2}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Landroid/app/AlarmManager;

    .line 31
    invoke-direct {p0, p1, p2, p3}, Lcom/instinct/trains/Bridge;->pi(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/app/PendingIntent;

    move-result-object p1

    .line 32
    nop

    .line 33
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    const/16 p3, 0x1f

    const/4 v2, 0x1

    if-lt p2, p3, :cond_0

    .line 34
    :try_start_1
    invoke-virtual {v1}, Landroid/app/AlarmManager;->canScheduleExactAlarms()Z

    move-result p2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    goto :goto_0

    :catchall_0
    move-exception p2

    const/4 p2, 0x0

    goto :goto_0

    .line 33
    :cond_0
    const/4 p2, 0x1

    .line 36
    :goto_0
    if-eqz p2, :cond_1

    :try_start_2
    invoke-virtual {v1, v0, p4, p5, p1}, Landroid/app/AlarmManager;->setExactAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V

    goto :goto_1

    .line 37
    :cond_1
    invoke-virtual {v1, v0, p4, p5, p1}, Landroid/app/AlarmManager;->setAndAllowWhileIdle(IJLandroid/app/PendingIntent;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 38
    :goto_1
    return v2

    .line 39
    :catchall_1
    move-exception p1

    return v0
.end method
