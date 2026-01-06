plugins {
    java
    war
}

group = "ru.itis"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    // Servlet API
    compileOnly("javax.servlet:javax.servlet-api:4.0.1")

    // JSP API
    compileOnly("javax.servlet.jsp:javax.servlet.jsp-api:2.3.3")

    // JSTL
    implementation("javax.servlet:jstl:1.2")

    // Spring JDBC
    implementation("org.springframework:spring-jdbc:5.3.30")

    // PostgreSQL Driver
    implementation("org.postgresql:postgresql:42.6.0")

    // HikariCP Connection Pool
    implementation("com.zaxxer:HikariCP:5.0.1")

    // JSoup для парсинга HTML
    implementation("org.jsoup:jsoup:1.17.1")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.30")
    annotationProcessor("org.projectlombok:lombok:1.18.30")

    // Jackson для JSON
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")

    // Apache HttpClient
    implementation("org.apache.httpcomponents:httpclient:4.5.14")

    // Logging
    implementation("ch.qos.logback:logback-classic:1.4.11")
    implementation("org.slf4j:slf4j-api:2.0.9")

    // Testing
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.3")
    testImplementation("org.mockito:mockito-core:5.5.0")

    implementation("de.mkammerer:argon2-jvm:2.11")
}

java {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
}

tasks.war {
    archiveFileName.set("ege-site.war")
}

tasks.test {
    useJUnitPlatform()
}