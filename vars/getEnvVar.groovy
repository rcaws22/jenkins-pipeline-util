def call(String param) {
    return sh(
      script: "echo \$$param",
      returnStdout: true
    ).trim()
}
