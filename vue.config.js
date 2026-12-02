module.exports = {
  devServer: {
    port: 8080,
    // 监听所有网卡，允许同一局域网内其他设备（手机/另一台电脑）通过本机 IP 访问
    host: '0.0.0.0',
    proxy: {
      '/api': {
        // 后端 WAR 上下文路径为 /dm-study（见 pom.xml finalName 与 Tomcat 部署名）
        target: 'http://localhost:8081/dm-study',
        changeOrigin: true,
        // 重写后端下发的会话 Cookie 路径；域置空改为 host-only Cookie，
        // 避免按 localhost 写 Domain 导致局域网 IP 访问时浏览器丢弃 Cookie
        cookiePathRewrite: '/',
        cookieDomainRewrite: ''
      }
    }
  }
}
