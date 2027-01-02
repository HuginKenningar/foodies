package foodies.rules

private val permission = Regex("<uses-permission[^>]*android:name=\"([^\"]+)\"")

private val allowedPermissions = setOf(
    "android.permission.INTERNET",
    "android.permission.ACCESS_LOCAL_NETWORK",
    "android.permission.CAMERA",
)

private const val OWN_PERMISSION = ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"

private val allowedGroups = listOf(
    "androidx.", "org.jetbrains", "org.jspecify", "org.checkerframework", "javax.inject", "jakarta.inject",
    "com.google.zxing", "com.google.guava", "com.google.auto.value", "com.google.code.findbugs",
    "com.microsoft.onnxruntime:onnxruntime-android:1.23.2", "com.google.dagger", "com.google.j2objc", "com.google.errorprone", "project",
)

fun unexpectedPermissions(manifest: String): List<String> = permission.findAll(manifest)
    .map { it.groupValues[1] }
    .filter { it !in allowedPermissions && !it.endsWith(OWN_PERMISSION) }
    .toList()

fun unexpectedLibraries(names: Collection<String>): List<String> =
    names.filter { name -> allowedGroups.none(name::startsWith) }.sorted()
