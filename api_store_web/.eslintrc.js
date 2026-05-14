module.exports = {
    extends: [
        'plugin:vue/vue3-recommended' // 使用 Vue3 推荐的规则集
    ],
    rules: {
        'vue/max-attributes-per-line': ['error', { singleline: 5 }], // 单行最多 5 个属性
        'vue/script-setup-uses-vars': 'error', // 校验 setup 语法糖变量
        'object-curly-spacing': ['error', 'always'], // 对象前后需要空格
        'array-bracket-newline': ['error', { minItems: 5 }], // 数组超过 5 个值换行
        'arrow-spacing': 'error', // 箭头函数前后需要空格
        'vue/block-tag-newline': ['error', { singleline: 'always', multiline: 'always' }] // 标签换行规范
    }
};