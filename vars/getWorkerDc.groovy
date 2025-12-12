def call() {
    def nnparts = env.NODE_NAME.split('-')
    return nnparts.size() ? nnparts[0].toLowerCase() : ''
}
