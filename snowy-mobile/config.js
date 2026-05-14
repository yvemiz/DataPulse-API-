const noTokenBackUrl = "/pages/auth/login";
const hasTokenBackUrl = "/pages/market/index"
    // 应用全局配置
export default {
    // 服务平台类型（SNOWY或SNOWY_CLOUD）
    SERVER_TYPE: 'SNOWY',
    // 是否是企业版
    IS_ENTTERPRISE: false,
    // 请求超时
    TIMEOUT: 10000,
    TOKEN_NAME: 'token',
    // Token前缀，注意最后有个空格，如不需要需设置空字符串 // Bearer
    TOKEN_PREFIX: '',
    // 系统基础配置，这些是数据库中保存起来的
    SYS_BASE_CONFIG: {
        // 默认logo
        SNOWY_SYS_LOGO: '/static/logo.png',
        // 背景图
        SNOWY_SYS_BACK_IMAGE: '',
        // 系统名称
        SNOWY_SYS_NAME: 'DataPulse',
        // 版本
        SNOWY_SYS_VERSION: '2.0',
        // 版权
        SNOWY_SYS_COPYRIGHT: 'DataPulse ©2026',
        // 版权跳转URL
        SNOWY_SYS_COPYRIGHT_URL: '',
        // 默认文件存储
        SNOWY_SYS_DEFAULT_FILE_ENGINE: 'LOCAL',
        // 是否开启验证码
        SNOWY_SYS_DEFAULT_CAPTCHA_OPEN: 'true',
        // 默认重置密码
        SNOWY_SYS_DEFAULT_PASSWORD: '123456'
    },
    // 是否启用环境配置页面
    ENABLE_CONFIG_PAGE: false,
    // 没有token访问退回页面
    NO_TOKEN_BACK_URL: noTokenBackUrl,
    // 不需要登录（没有token）页面白名单
    NO_TOKEN_WHITE_LIST: [
        noTokenBackUrl,
        '/',
        '/pages/common/webview/index',
        '/pages/market/index',
        '/pages/forum/index',
        '/pages/auth/register',
    ],
    // 有token访问退回页面
    HAS_TOKEN_BACK_URL: hasTokenBackUrl,
    // 登录（有token）可以访问的页面白名单
    HAS_TOKEN_WHITE_LIST: [
        hasTokenBackUrl,
        '/pages/market/index',
        '/pages/forum/index',
        '/pages/msg/index',
        '/pages/msg/detail',
        '/pages/mine/index',
        '/pages/mine/info/edit',
        '/pages/mine/pwd/index',
        '/pages/mine/info/index',
    ]
}