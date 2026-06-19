package org.example.helloworld;

import io.quarkus.test.junit.QuarkusIntegrationTest;

/**
 * Runs the same assertions as {@link HelloResourceTest}, but against the
 * compiled native binary instead of the JVM. Only exercised when the
 * `native` Maven profile is active — see pom.xml.
 */
@QuarkusIntegrationTest
class HelloResourceIT extends HelloResourceTest {}
