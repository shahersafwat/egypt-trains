.class public Lcom/instinct/trains/ApkProvider;
.super Landroid/content/ContentProvider;
.source "ApkProvider.java"


# static fields
.field public static final AUTHORITY:Ljava/lang/String; = "com.instinct.trains.exports"


# direct methods
.method public constructor <init>()V
    .registers 1

    .line 12
    invoke-direct {p0}, Landroid/content/ContentProvider;-><init>()V

    return-void
.end method

.method private apk()Ljava/io/File;
    .registers 3

    .line 16
    new-instance v0, Ljava/io/File;

    invoke-virtual {p0}, Lcom/instinct/trains/ApkProvider;->getContext()Landroid/content/Context;

    move-result-object v1

    invoke-virtual {v1}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    move-result-object v1

    iget-object v1, v1, Landroid/content/pm/ApplicationInfo;->sourceDir:Ljava/lang/String;

    invoke-direct {v0, v1}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    return-object v0
.end method

.method private static nameOf(Landroid/net/Uri;)Ljava/lang/String;
    .registers 1

    .line 20
    invoke-virtual {p0}, Landroid/net/Uri;->getLastPathSegment()Ljava/lang/String;

    move-result-object p0

    .line 21
    if-nez p0, :cond_8

    const-string p0, "app.apk"

    :cond_8
    return-object p0
.end method


# virtual methods
.method public delete(Landroid/net/Uri;Ljava/lang/String;[Ljava/lang/String;)I
    .registers 4

    .line 56
    const/4 p1, 0x0

    return p1
.end method

.method public getType(Landroid/net/Uri;)Ljava/lang/String;
    .registers 3

    .line 31
    invoke-static {p1}, Lcom/instinct/trains/ApkProvider;->nameOf(Landroid/net/Uri;)Ljava/lang/String;

    move-result-object p1

    .line 32
    const-string v0, ".apk"

    invoke-virtual {p1, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result p1

    if-eqz p1, :cond_f

    const-string p1, "application/vnd.android.package-archive"

    return-object p1

    .line 33
    :cond_f
    const-string p1, "application/octet-stream"

    return-object p1
.end method

.method public insert(Landroid/net/Uri;Landroid/content/ContentValues;)Landroid/net/Uri;
    .registers 3

    .line 51
    const/4 p1, 0x0

    return-object p1
.end method

.method public onCreate()Z
    .registers 2

    .line 26
    const/4 v0, 0x1

    return v0
.end method

.method public openFile(Landroid/net/Uri;Ljava/lang/String;)Landroid/os/ParcelFileDescriptor;
    .registers 3
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/FileNotFoundException;
        }
    .end annotation

    .line 38
    invoke-direct {p0}, Lcom/instinct/trains/ApkProvider;->apk()Ljava/io/File;

    move-result-object p1

    const/high16 p2, 0x10000000

    invoke-static {p1, p2}, Landroid/os/ParcelFileDescriptor;->open(Ljava/io/File;I)Landroid/os/ParcelFileDescriptor;

    move-result-object p1

    return-object p1
.end method

.method public query(Landroid/net/Uri;[Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;Ljava/lang/String;)Landroid/database/Cursor;
    .registers 7

    .line 43
    invoke-direct {p0}, Lcom/instinct/trains/ApkProvider;->apk()Ljava/io/File;

    move-result-object p2

    .line 44
    new-instance p3, Landroid/database/MatrixCursor;

    const-string p4, "_display_name"

    const-string p5, "_size"

    filled-new-array {p4, p5}, [Ljava/lang/String;

    move-result-object p4

    const/4 p5, 0x1

    invoke-direct {p3, p4, p5}, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;I)V

    .line 45
    const/4 p4, 0x2

    new-array p4, p4, [Ljava/lang/Object;

    const/4 v0, 0x0

    invoke-static {p1}, Lcom/instinct/trains/ApkProvider;->nameOf(Landroid/net/Uri;)Ljava/lang/String;

    move-result-object p1

    aput-object p1, p4, v0

    invoke-virtual {p2}, Ljava/io/File;->length()J

    move-result-wide p1

    long-to-int p2, p1

    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    move-result-object p1

    aput-object p1, p4, p5

    invoke-virtual {p3, p4}, Landroid/database/MatrixCursor;->addRow([Ljava/lang/Object;)V

    .line 46
    return-object p3
.end method

.method public update(Landroid/net/Uri;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I
    .registers 5

    .line 61
    const/4 p1, 0x0

    return p1
.end method
