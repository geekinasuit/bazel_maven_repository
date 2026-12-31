# Description:
#   This workspace's maven dependencies, declared through a module extension of its own.
load("@maven_repository_rules//maven:maven.bzl", "maven_repository_specification")

_AUTO_VALUE_BUILD_SNIPPET_WITH_PLUGIN = """
load("@rules_java//java:defs.bzl", "java_library", "java_plugin")

java_library(
   name = "value",
   exports = [":auto-value-annotations"],
   exported_plugins = [":plugin"],
   visibility = ["//visibility:public"],
)

raw_jvm_import(
    name = "auto-value-processor",
    jar = "@com_google_auto_value_auto_value//maven",
)

java_plugin(
   name = "plugin",
   processor_class = "com.google.auto.value.processor.AutoValueProcessor",
   generates_api = True,
   deps = [":auto-value-processor"],
)
"""

# ":dagger" is a wrapper that also applies the annotation processor. The processor itself depends on
# dagger, so dependency_target_substitutes points it at ":dagger-api" instead, to avoid a cycle.
_DAGGER_BUILD_SNIPPET_WITH_PLUGIN = """
load("@rules_java//java:defs.bzl", "java_library", "java_plugin")

java_library(
   name = "dagger",
   exports = [":dagger-api"],
   exported_plugins = [":dagger-plugin"],
   visibility = ["//visibility:public"],
)

raw_jvm_import(
    name = "dagger-api",
    jar = "@com_google_dagger_dagger//maven",
    deps = ["@maven//javax/inject:javax_inject"],
)

java_plugin(
   name = "dagger-plugin",
   processor_class = "dagger.internal.codegen.ComponentProcessor",
   generates_api = True,
   deps = [":dagger-compiler"],
)
"""

# Matches the rules_kotlin default compiler.
_KOTLIN_VERSION = "2.5.0"

def _maven_deps_impl(_module_ctx):
    maven_repository_specification(
        name = "maven",
        artifacts = {
            "com.google.auto.value:auto-value:1.6.3": {
                "insecure": True,
                "build_snippet": _AUTO_VALUE_BUILD_SNIPPET_WITH_PLUGIN,
            },
            "com.google.auto.value:auto-value-annotations:1.6.3": {"insecure": True},
            "com.google.errorprone:error_prone_annotations:2.1.3": {"insecure": True},
            "com.google.guava:guava:25.0-jre": {
                "sha256": "3fd4341776428c7e0e5c18a7c10de129475b69ab9d30aeafbb5c277bb6074fa9",
                # Not listed below, so generation fails if the exclusion stops working.
                "exclude": ["com.google.code.findbugs:jsr305"],
            },
            "com.google.j2objc:j2objc-annotations:1.1": {"insecure": True},
            "junit:junit:4.13": {"insecure": True, "testonly": True},
            "org.checkerframework:checker-compat-qual:2.5.5": {"insecure": True},
            "org.codehaus.mojo:animal-sniffer-annotations:1.14": {"insecure": True},
            "org.hamcrest:hamcrest-core:1.3": {"insecure": True, "testonly": True},

            # Dagger, and the closure of its annotation processor.
            "com.google.dagger:dagger:2.20": {
                "insecure": True,
                "build_snippet": _DAGGER_BUILD_SNIPPET_WITH_PLUGIN,
            },
            "com.google.dagger:dagger-compiler:2.20": {"insecure": True},
            "com.google.dagger:dagger-producers:2.20": {"insecure": True},
            "com.google.dagger:dagger-spi:2.20": {"insecure": True},
            "com.google.errorprone:javac-shaded:9+181-r4173-1": {"insecure": True},
            "com.google.googlejavaformat:google-java-format:1.6": {"insecure": True},
            "com.squareup:javapoet:1.11.1": {"insecure": True},
            "javax.annotation:jsr250-api:1.0": {"insecure": True},
            "javax.inject:javax.inject:1": {"insecure": True},

            "com.google.truth:truth:0.42": {"insecure": True, "testonly": True},
            "com.googlecode.java-diff-utils:diffutils:1.3.0": {"insecure": True},
            "org.checkerframework:checker-qual:2.5.3": {"insecure": True},

            "org.jetbrains.kotlin:kotlin-stdlib:%s" % _KOTLIN_VERSION: {"insecure": True},
            "org.jetbrains.kotlin:kotlin-test:%s" % _KOTLIN_VERSION: {"insecure": True},
            "org.jetbrains:annotations:13.0": {"insecure": True},

            # Not used by any target: generation once failed on these.
            "com.android.tools.build:builder-model:2.3.0": {"insecure": True},
            "com.android.tools:annotations:25.3.0": {"insecure": True},
            "javax.annotation:javax.annotation-api:1.2": {"insecure": True},

            # An .aar artifact with resources and .aar dependencies, and its closure.
            "androidx.core:core:1.1.0": {"insecure": True},
            "androidx.annotation:annotation:1.1.0": {"insecure": True},
            "androidx.arch.core:core-common:2.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-common:2.0.0": {"insecure": True},
            "androidx.collection:collection:1.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-runtime:2.0.0": {"insecure": True},
            "androidx.versionedparcelable:versionedparcelable:1.1.0": {"insecure": True},

            # An .aar artifact whose POM does not list the dependencies it needs, and their closure.
            "com.helpshift:android-helpshift-aar:7.8.0": {
                "insecure": True,
                "include": [
                    "androidx.cardview:cardview",
                    "androidx.recyclerview:recyclerview",
                    "com.google.android.material:material",
                ],
            },
            "androidx.appcompat:appcompat:1.0.0": {"insecure": True},
            "androidx.arch.core:core-runtime:2.0.0": {"insecure": True},
            "androidx.asynclayoutinflater:asynclayoutinflater:1.0.0": {"insecure": True},
            "androidx.cardview:cardview:1.0.0": {"insecure": True},
            "androidx.coordinatorlayout:coordinatorlayout:1.0.0": {"insecure": True},
            "androidx.cursoradapter:cursoradapter:1.0.0": {"insecure": True},
            "androidx.customview:customview:1.0.0": {"insecure": True},
            "androidx.documentfile:documentfile:1.0.0": {"insecure": True},
            "androidx.drawerlayout:drawerlayout:1.0.0": {"insecure": True},
            "androidx.fragment:fragment:1.0.0": {"insecure": True},
            "androidx.interpolator:interpolator:1.0.0": {"insecure": True},
            "androidx.legacy:legacy-support-core-ui:1.0.0": {"insecure": True},
            "androidx.legacy:legacy-support-core-utils:1.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-livedata-core:2.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-livedata:2.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-viewmodel:2.0.0": {"insecure": True},
            "androidx.loader:loader:1.0.0": {"insecure": True},
            "androidx.localbroadcastmanager:localbroadcastmanager:1.0.0": {"insecure": True},
            "androidx.print:print:1.0.0": {"insecure": True},
            "androidx.recyclerview:recyclerview:1.1.0": {"insecure": True},
            "androidx.slidingpanelayout:slidingpanelayout:1.0.0": {"insecure": True},
            "androidx.swiperefreshlayout:swiperefreshlayout:1.0.0": {"insecure": True},
            "androidx.transition:transition:1.0.0": {"insecure": True},
            "androidx.vectordrawable:vectordrawable-animated:1.0.0": {"insecure": True},
            "androidx.vectordrawable:vectordrawable:1.0.0": {"insecure": True},
            "androidx.viewpager:viewpager:1.0.0": {"insecure": True},
            "com.google.android.material:material:1.0.0": {"insecure": True},
        },
        dependency_target_substitutes = {
            "com.google.dagger": {
                "@maven//com/google/dagger:dagger": "@maven//com/google/dagger:dagger-api",
            },
        },
        generate_rules_jvm_compatability_targets = True,
        repository_urls = {
            "central": "https://repo1.maven.org/maven2",
            "google": "https://dl.google.com/dl/android/maven2",
        },
        use_jetifier = True,
    )

maven_deps = module_extension(implementation = _maven_deps_impl)
