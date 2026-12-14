#
# Copyright (C) 2020 Square, Inc.
#
# Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
# in compliance with the License. You may obtain a copy of the License at
#
# http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software distributed under the License
# is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
# or implied. See the License for the specific language governing permissions and limitations under
# the License.
#
# Description:
#   kramer's maven dependencies.
load("@maven_repository_rules//maven:maven.bzl", "maven_repository_specification")

# Kotlin stdlib/reflect version kramer links against; matches the rules_kotlin default compiler.
KOTLIN_VERSION = "2.5.0"

def _maven_deps_impl(_module_ctx):
    maven_repository_specification(
        name = "maven",

        # The artifact spec list.
        artifacts = {
            "com.github.ajalt:clikt:2.7.1": {
                "insecure": True,
                "exclude": ["org.jetbrains.kotlin:kotlin-stdlib-common"],
            },
            "com.google.code.findbugs:jsr305:3.0.2": {"insecure": True},
            "com.google.errorprone:error_prone_annotations:2.3.1": {"insecure": True},
            "com.google.guava:guava:27.1-jre": {
                "insecure": True,
                "exclude": [
                    "com.google.guava:failureaccess",
                    "com.google.guava:listenablefuture",
                ],
            },
            "com.google.j2objc:j2objc-annotations:1.1": {"insecure": True},
            "com.google.truth:truth:1.0": {
                "insecure": True,
                "testonly": True,
                "exclude": ["com.google.auto.value:auto-value-annotations"],
            },
            "com.googlecode.java-diff-utils:diffutils:1.3.0": {"insecure": True},
            "com.squareup.moshi:moshi:1.9.2": {"insecure": True},
            "com.squareup.moshi:moshi-kotlin:1.9.2": {"insecure": True},
            "com.squareup.okhttp3:okhttp:4.4.1": {"insecure": True},
            "com.squareup.okio:okio:2.4.3": {
                "insecure": True,
                "exclude": ["org.jetbrains.kotlin:kotlin-stdlib-common"],
            },
            "com.squareup.tools.build:maven-archeologist:0.0.8": {"insecure": True},
            "junit:junit:4.13": {
                "insecure": True,
                "testonly": True,
            },
            "org.apache.commons:commons-lang3:3.8.1": {"insecure": True},
            "org.apache.maven:maven-artifact:3.6.3": {"insecure": True},
            "org.apache.maven:maven-builder-support:3.6.3": {"insecure": True},
            "org.apache.maven:maven-model-builder:3.6.3": {
                "insecure": True,
                "exclude": [
                    "javax.inject:javax.inject",
                    "org.eclipse.sisu:org.eclipse.sisu.inject",
                ],
            },
            "org.apache.maven:maven-model:3.6.3": {"insecure": True},
            "org.checkerframework:checker-compat-qual:2.5.5": {"insecure": True},
            "org.checkerframework:checker-qual:2.5.2": {"insecure": True},
            "org.codehaus.mojo:animal-sniffer-annotations:1.17": {"insecure": True},
            "org.codehaus.plexus:plexus-interpolation:1.25": {"insecure": True},
            "org.codehaus.plexus:plexus-utils:3.2.1": {"insecure": True},
            "org.hamcrest:hamcrest-core:1.3": {"insecure": True},
            "org.jetbrains.kotlin:kotlin-reflect:%s" % KOTLIN_VERSION: {"insecure": True},
            "org.jetbrains.kotlin:kotlin-stdlib:%s" % KOTLIN_VERSION: {"insecure": True},
            "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.3.5": {
                "insecure": True,
                # Published as a POM with no jar since Kotlin 2.x; JVM code does not need it.
                "exclude": ["org.jetbrains.kotlin:kotlin-stdlib-common"],
            },
            "org.jetbrains:annotations:13.0": {"insecure": True},
            "org.pantsbuild:jarjar:1.7.2": {
                "insecure": True,
                "exclude": [
                    "org.apache.ant:ant",
                    "org.apache.maven:maven-plugin-api",
                ],
            },
            "org.ow2.asm:asm:7.1": {"insecure": True},
            "org.ow2.asm:asm-analysis:7.1": {"insecure": True},
            "org.ow2.asm:asm-commons:7.1": {"insecure": True},
            "org.ow2.asm:asm-tree:7.1": {"insecure": True},
        },
        repository_urls = {
            "central": "https://repo1.maven.org/maven2",
            "google": "https://maven.google.com",
        },
    )

maven_deps = module_extension(implementation = _maven_deps_impl)
