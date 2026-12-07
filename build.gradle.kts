tasks.register("test") {
    dependsOn(":app:test")
}

tasks.register("build") {
    dependsOn(":app:build")
}
