# Description:
#   This workspace's maven dependencies, declared through a module extension of its own.
load("@maven_repository_rules//maven:maven.bzl", "maven_repository_specification")

_AUTO_VALUE_BUILD_SNIPPET_WITH_PLUGIN = """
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

            # An .aar artifact with resources and .aar dependencies, and its closure.
            "androidx.core:core:1.1.0": {"insecure": True},
            "androidx.annotation:annotation:1.1.0": {"insecure": True},
            "androidx.arch.core:core-common:2.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-common:2.0.0": {"insecure": True},
            "androidx.collection:collection:1.0.0": {"insecure": True},
            "androidx.lifecycle:lifecycle-runtime:2.0.0": {"insecure": True},
            "androidx.versionedparcelable:versionedparcelable:1.1.0": {"insecure": True},
        },
        generate_rules_jvm_compatability_targets = True,
        jetifier_excludes = ["androidx.*:*"],
        repository_urls = {
            "central": "https://repo1.maven.org/maven2",
            "google": "https://dl.google.com/dl/android/maven2",
        },
        use_jetifier = True,
    )

maven_deps = module_extension(implementation = _maven_deps_impl)
