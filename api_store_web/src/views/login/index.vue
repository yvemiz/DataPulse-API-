<template>
  <div class="login-container">
    <section class="login-hero">
      <div class="brand-pill">DataPulse API Store</div>
      <h1>连接开发者与高质量 API 能力</h1>
      <p>
        登录后即可发布接口、订阅服务、参与论坛讨论，并管理你的 API 创作与社区资产。
      </p>
      <div class="hero-metrics">
        <div>
          <strong>API</strong>
          <span>能力市场</span>
        </div>
        <div>
          <strong>Forum</strong>
          <span>开发交流</span>
        </div>
        <div>
          <strong>Chat</strong>
          <span>即时私信</span>
        </div>
      </div>
    </section>

    <el-card class="login-card" shadow="never">
      <div class="card-heading">
        <span>Welcome back</span>
        <h2>{{ activeTab === 'login' ? '登录账户' : '创建账户' }}</h2>
        <p>{{ activeTab === 'login' ? '继续管理你的接口、订阅与社区消息。' : '加入 DataPulse，开始发布和发现 API。' }}</p>
      </div>

      <el-tabs v-model="activeTab" class="tab-container">
        <!-- 登录标签页 -->
        <el-tab-pane label="登录" name="login">
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            label-position="top"
            class="form-container"
          >
            <el-form-item label="用户名" prop="account">
              <el-input
                v-model="loginForm.account"
                placeholder="请输入用户名"
                prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="loginForm.password"
                type="password"
                placeholder="请输入密码"
                prefix-icon="Lock"
                clearable
                show-password
              />
            </el-form-item>
            <el-form-item label="验证码" prop="code">
              <div class="code-input">
                <el-input
                  v-model="loginForm.code"
                  placeholder="请输入验证码"
                  prefix-icon="Code"
                  clearable
                />
                <el-image
                  :src="codeImg"
                  class="code-img"
                  @click="refreshCode"
                />
              </div>
            </el-form-item>
            <el-form-item class="btn-group">
              <el-button type="primary" @click="handleLogin" class="submit-btn">登 录</el-button>
              <el-button @click="resetLoginForm" class="reset-btn">重 置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <!-- 注册标签页 -->
        <el-tab-pane label="注册" name="register">
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            label-position="top"
            class="form-container"
          >
            <el-form-item label="用户名" prop="account">
              <el-input
                v-model="registerForm.account"
                placeholder="请输入用户名"
                prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item label="密码" prop="password">
              <el-input
                v-model="registerForm.password"
                type="password"
                placeholder="请输入6-16位密码"
                prefix-icon="Lock"
                clearable
                show-password
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="repassword">
              <el-input
                v-model="registerForm.repassword"
                type="password"
                placeholder="请再次输入密码"
                prefix-icon="Lock"
                clearable
                show-password
              />
            </el-form-item>
            <el-form-item label="验证码" prop="code">
              <div class="code-input">
                <el-input
                  v-model="registerForm.code"
                  placeholder="请输入验证码"
                  prefix-icon="Code"
                  clearable
                />
                <el-image
                  :src="codeImg"
                  class="code-img"
                  @click="refreshCode"
                />
              </div>
            </el-form-item>
            <el-form-item class="btn-group">
              <el-button type="primary" @click="handleRegister" class="submit-btn">注 册</el-button>
              <el-button @click="resetRegisterForm" class="reset-btn">重 置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { loginApi, registerApi,getPicCaptcha } from '../../http/data/login'
import smCrypto from '@/utils/smCrypto'
import { useUserStore } from '@/store/user'
import { useRouter } from 'vue-router'
const router = useRouter()

// // 测试
onMounted(() => {
  getCodeImg()
})
//   test()
// })
// const test = async () => { 
//   const res = await alldata({
//     account: 'usertest',
//     password: '94b5362311a0d3cd854d071bf576856ff075ce425bc3acb88ea934fd66ff064992a0fb17e46b88af87539329002a3b6d30b609315b77176d0427a4a01e40f54be8ba401e6541356d62cd411a6096eb92cb82e72c56b1a170f4c5522b93adb77447c28446368b'
//   })
//   console.log(res)



// 激活的标签页（登录/注册）

const activeTab = ref('login')

// 登录表单数据
const loginForm = reactive({
  account: '',
  password: '',
  code: ''
})
// 登录表单验证规则
const loginRules = reactive({
  account: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 16, message: '密码长度为6-16位', trigger: 'blur' }],
  code: [{ required: true, message: '请输入验证码', trigger: 'blur' }, { len: 4, message: '验证码为4位', trigger: 'blur' }]
})
// 登录表单Ref
const loginFormRef = ref(null)

// 注册表单数据
const registerForm = reactive({
  account: '',
  password: '',
  repassword: '',
  code: ''
})
// 注册表单验证规则
const registerRules = reactive({
  account: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, max: 16, message: '密码长度为6-16位', trigger: 'blur' }],
  repassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== registerForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
   code: [{ required: true, message: '请输入验证码', trigger: 'blur' }, { len: 4, message: '验证码为4位', trigger: 'blur' }]

})
// 注册表单Ref
const registerFormRef = ref(null)

// 模拟验证码图片（实际项目替换为后端接口）

const codeImg = ref('')
const codeValue = ref('')
const getCodeImg = () =>{
  getPicCaptcha().then(res=>{
    codeImg.value = res.data.validCodeBase64
    codeValue.value = res.data.validCodeReqNo
  })

}
// 刷新验证码
const refreshCode = () => {
  getCodeImg()
}

// 登录提交
const userStore = useUserStore()
const handleLogin = () => {
  refreshCode()
  loginFormRef.value.validate((valid) => {
    if (valid) {
      // 实际项目替换为后端登录接口请求
      loginApi( {
        account: loginForm.account,
					// 密码进行SM2加密，传输过程中看到的只有密文，后端存储使用hash
        password: smCrypto.doSm2Encrypt(loginForm.password),
        validCode: loginForm.code,
        validCodeReqNo: codeValue.value
      } ).then( res => {
        if (res.code !== 200) {
          ElMessage.error('登录失败！' + res.msg )
          return
        }

        userStore.login({
          userId: '',
          username: '',
          account: loginForm.account,
          email: '',
          token: res.data,
          permissions: ''
        })
          ElMessage.success('登录成功！')
          const redirect = router.currentRoute.value.query.redirect
          router.push(typeof redirect === 'string' && redirect ? redirect : '/')
      }).catch( err => {
        ElMessage.error('登录失败！' + err.message )
      })
     
      // 登录成功后的逻辑：如跳转到首页、存储token等
    } else {
      ElMessage.error('表单验证失败，请检查输入！')
      return false
    }
  })
}

// 重置登录表单
const resetLoginForm = () => {
  loginFormRef.value.resetFields()
  refreshCode() // 重置时刷新验证码
}

// 注册提交
const handleRegister = () => {
  refreshCode()
  registerFormRef.value.validate((valid) => {
    if (valid) {
      registerApi({
        account: registerForm.account,
        password: smCrypto.doSm2Encrypt(registerForm.password),
        validCode: registerForm.code,
        validCodeReqNo: codeValue.value
      })
      .then( res => {
        if (res.code !== 200) {
          ElMessage.error('注册失败！' + res.msg )
          return
        }
      })
      ElMessage.success('注册成功！请登录')
      console.log('注册表单数据：', registerForm)
      // 注册成功后切换到登录标签页

      activeTab.value = 'login'
      resetRegisterForm()
    } else {
      ElMessage.error('表单验证失败，请检查输入！')
      return false
    }
  })
}

// 重置注册表单
const resetRegisterForm = () => {
  registerFormRef.value.resetFields()
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: grid;
  grid-template-columns: minmax(280px, 420px) 460px;
  justify-content: center;
  align-items: center;
  gap: 34px;
  padding: 88px max(28px, calc((100vw - 1180px) / 2)) 36px;
  box-sizing: border-box;
  position: relative;
}

.login-hero {
  position: relative;
  z-index: 1;
  padding: 30px;
  border-radius: 28px;
  background:
    radial-gradient(circle at top right, rgba(96, 165, 250, 0.18), transparent 34%),
    rgba(255, 255, 255, 0.78);
  color: #0f172a;
  border: 1px solid rgba(226, 232, 240, 0.86);
  box-shadow: 0 18px 50px rgba(15, 23, 42, 0.08);
  backdrop-filter: blur(12px);
}

.brand-pill {
  display: inline-flex;
  align-items: center;
  padding: 8px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(37, 99, 235, 0.16);
  color: #2563eb;
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.login-hero h1 {
  max-width: 620px;
  margin: 22px 0 14px;
  font-size: clamp(30px, 4vw, 46px);
  line-height: 1.12;
  letter-spacing: -0.035em;
}

.login-hero p {
  max-width: 560px;
  margin: 0;
  color: #64748b;
  font-size: 15px;
  line-height: 1.9;
}

.hero-metrics {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
  margin-top: 34px;
}

.hero-metrics div {
  padding: 14px;
  border-radius: 20px;
  background: rgba(248, 251, 255, 0.92);
  border: 1px solid rgba(226, 232, 240, 0.9);
}

.hero-metrics strong {
  display: block;
  font-size: 20px;
  line-height: 1.2;
  color: #0f172a;
}

.hero-metrics span {
  display: block;
  margin-top: 8px;
  color: #64748b;
  font-size: 13px;
}

.login-card {
  position: relative;
  z-index: 1;
  width: 100%;
  border: 1px solid rgba(226, 232, 240, 0.9);
  border-radius: 28px;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 24px 70px rgba(15, 23, 42, 0.12);
  backdrop-filter: blur(16px);
}

.login-card :deep(.el-card__body) {
  padding: 30px;
}

.card-heading span {
  color: #2563eb;
  font-size: 12px;
  font-weight: 800;
  letter-spacing: 0.08em;
  text-transform: uppercase;
}

.card-heading h2 {
  margin: 8px 0 8px;
  color: #0f172a;
  font-size: 28px;
  line-height: 1.25;
}

.card-heading p {
  margin: 0;
  color: #64748b;
  font-size: 14px;
  line-height: 1.7;
}

.tab-container {
  margin-top: 24px;
}

.tab-container :deep(.el-tabs__header) {
  margin-bottom: 22px;
}

.tab-container :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.tab-container :deep(.el-tabs__nav) {
  width: 100%;
  padding: 4px;
  border-radius: 999px;
  background: #eef4ff;
}

.tab-container :deep(.el-tabs__item) {
  flex: 1;
  height: 40px;
  padding: 0;
  border-radius: 999px;
  color: #64748b;
  font-weight: 700;
  text-align: center;
}

.tab-container :deep(.el-tabs__item.is-active) {
  color: #ffffff;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
}

.tab-container :deep(.el-tabs__active-bar) {
  display: none;
}

.form-container {
  margin-top: 0;
}

.form-container :deep(.el-form-item__label) {
  color: #334155;
  font-weight: 700;
}

.form-container :deep(.el-input__wrapper) {
  min-height: 46px;
  border-radius: 16px;
  background: #f8fbff;
  box-shadow: 0 0 0 1px rgba(148, 163, 184, 0.18) inset;
  transition: box-shadow 0.22s ease, transform 0.22s ease;
}

.form-container :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px rgba(37, 99, 235, 0.24) inset;
}

.form-container :deep(.el-input__wrapper.is-focus) {
  transform: translateY(-1px);
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.22) inset;
}

.code-input {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.code-img {
  width: 118px;
  height: 46px;
  flex: 0 0 auto;
  cursor: pointer;
  border-radius: 14px;
  overflow: hidden;
  border: 1px solid #dbe7f8;
  background: #f8fbff;
}

.btn-group {
  margin-top: 16px;
}

.btn-group :deep(.el-form-item__content) {
  display: grid;
  grid-template-columns: 1fr 120px;
  gap: 12px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  border: none;
  border-radius: 16px;
  font-weight: 700;
  background: linear-gradient(135deg, #2563eb, #0ea5e9);
  box-shadow: 0 14px 28px rgba(37, 99, 235, 0.24);
}

.reset-btn {
  width: 100%;
  height: 46px;
  border-radius: 16px;
  font-weight: 700;
}

@media (max-width: 980px) {
  .login-container {
    grid-template-columns: 1fr;
    padding: 88px 18px 28px;
  }

  .login-hero {
    padding: 28px;
  }
}

@media (max-width: 640px) {
  .login-hero h1 {
    font-size: 34px;
  }

  .hero-metrics {
    grid-template-columns: 1fr;
  }

  .btn-group :deep(.el-form-item__content),
  .code-input {
    grid-template-columns: 1fr;
    flex-direction: column;
    align-items: stretch;
  }

  .code-img {
    width: 100%;
  }
}
</style>
