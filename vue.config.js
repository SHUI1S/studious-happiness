module.exports = {
  devServer: {
    port: 8080,
    proxy: {
      '/api': {
        // 后端 WAR 上下文路径为 /dm-study（见 pom.xml finalName 与 Tomcat 部署名）
        target: 'http://localhost:8081/dm-study',
        changeOrigin: true
      }
    }
  }
}
