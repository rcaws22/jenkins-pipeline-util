def call() {
  return new ServerSocket(0).withCloseable { socket -> socket.getLocalPort() }
}
