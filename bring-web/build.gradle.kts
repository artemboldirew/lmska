plugins {
    id("java-library")
}

group = "com.github.artemboldirew"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    api(project(":bring"))
    implementation(project(":lmska-common"))
    api("org.apache.tomcat.embed:tomcat-embed-core:10.1.62")

    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}
