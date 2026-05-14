<template>
  <div class="navbar-shell">
    <div class="navbar-wrapper">
      <div class="navbar-left">
        <div class="brand">
          <div class="brand-logo">DP</div>
          <div class="brand-copy">
            <div class="brand-name">DataPulse</div>
            <div class="brand-subtitle">API STORE</div>
          </div>
        </div>
        <div class="nav-ellipsis-wrapper">
          <el-dropdown trigger="click" @command="handleNavCommand">
            <span class="nav-ellipsis">...</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="/">产品介绍</el-dropdown-item>
                <el-dropdown-item command="/Producation">api市场</el-dropdown-item>
                <el-dropdown-item command="/Forum">论坛</el-dropdown-item>
                <el-dropdown-item command="/Message">消息</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
        <el-menu
          :default-active="activeIndex2"
          class="navbar-menu"
          mode="horizontal"
          background-color="transparent"
          text-color="#4B5563"
          router
          active-text-color="#111827">
          <el-menu-item index="/">产品介绍</el-menu-item>
          <el-menu-item index="/Producation">api市场</el-menu-item>
          <el-menu-item index="/Forum">论坛</el-menu-item>
          <el-menu-item index="/Message">消息</el-menu-item>
        </el-menu>
      </div>

      <div class="navbar-right">
        <div class="nav-actions">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-chip">
              <el-avatar
                size="small"
                :src="avatarUrl"
                class="user-avatar"
              />
              <span class="user-label">账户</span>
              <span class="user-status-dot"></span>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { logoutApi } from '@/http/data/login'

export default {
  data() {
    return {
      avatarUrl: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'
    }
  },
  computed: {
    activeIndex2() {
      const path = this.$route.path
      if (path.startsWith('/Forum')) return '/Forum'
      if (path.startsWith('/Producation')) return '/Producation'
      return path
    }
  },
  methods: {
    async handleCommand(cmd) {
      if (cmd === 'profile') {
        this.$router.push('/my')
      } else if (cmd === 'logout') {
        try {
          await ElMessageBox.confirm('确定要退出当前登录状态吗？', '退出登录', {
            confirmButtonText: '退出',
            cancelButtonText: '取消',
            type: 'warning'
          })
          const userStore = useUserStore()
          const res = await logoutApi()
          if (res && res.code !== 200) {
            this.$message.error(res.msg || '退出登录失败，请稍后再试')
            return
          }
          await userStore.logout(0)
          this.$message.success('已退出登录')
          this.$router.push('/Login')
        } catch (error) {
          if (error !== 'cancel') {
            this.$message.error('退出登录失败，请稍后再试')
          }
        }
      }
    },
    handleNavCommand(path) {
      if (path && path !== this.$route.path) {
        this.$router.push(path)
      }
    }
  }
}
</script>

<style scoped>
.navbar-shell {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  display: flex;
  justify-content: center;
  padding: 12px 16px 0;
  /* background: radial-gradient(circle at top left, #eef2ff 0, #f9fafb 40%, #ffffff 100%); */
}

.navbar-wrapper {
  max-width: 900px;
  width: 100%;
  height: 56px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.95);
  box-shadow: 0 18px 45px rgba(15, 23, 42, 0.12);
}

.navbar-left {
  display: flex;
  align-items: center;
  flex: 1;
}

.brand {
  display: flex;
  align-items: center;
  margin-right: 24px;
}

.brand-logo {
  width: 42px;
  height: 42px;
  border-radius: 14px;
  background: linear-gradient(135deg, #2f6bff 0%, #4da2ff 100%);
  color: #ffffff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 800;
  margin-right: 12px;
  flex-shrink: 0;
  box-shadow: 0 10px 24px rgba(47, 107, 255, 0.24);
}

.brand-copy {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.brand-name {
  font-size: 17px;
  font-weight: 700;
  line-height: 1.05;
  letter-spacing: -0.02em;
  color: #111827;
}

.brand-subtitle {
  margin-top: 2px;
  font-size: 10px;
  font-weight: 700;
  letter-spacing: 0.14em;
  color: #64748b;
}

.nav-ellipsis-wrapper {
  display: none;
}

.nav-ellipsis {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  margin-right: 4px;
  font-size: 22px;
  color: #4b5563;
  cursor: pointer;
}

.navbar-menu {
  flex: 1;
  border-bottom: none;
}

.navbar-menu .el-menu-item {
  height: 56px;
  line-height: 56px;
  padding: 0 14px;
  font-size: 14px;
}

.navbar-menu .el-menu-item:hover {
  background: transparent;
}

.navbar-right {
  display: flex;
  align-items: center;
}

.nav-actions {
  display: flex;
  align-items: center;
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px 5px 8px;
  border-radius: 999px;
  background: linear-gradient(180deg, rgba(255, 255, 255, 0.96) 0%, rgba(244, 247, 255, 0.98) 100%);
  border: 1px solid rgba(226, 232, 240, 0.95);
  box-shadow: 0 8px 18px rgba(15, 23, 42, 0.08);
}

.user-avatar {
  flex-shrink: 0;
}

.user-label {
  font-size: 13px;
  font-weight: 600;
  color: #334155;
}

.user-status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #4ade80;
  box-shadow: 0 0 0 3px rgba(74, 222, 128, 0.16);
}

@media (max-width: 768px) {
  .navbar-shell {
    padding: 10px 12px 0;
  }

  .navbar-wrapper {
    height: 54px;
    padding: 0 14px;
  }

  .brand {
    margin-right: 14px;
  }

  .brand-logo {
    width: 38px;
    height: 38px;
    margin-right: 10px;
    font-size: 16px;
  }

  .brand-name {
    font-size: 15px;
  }

  .brand-subtitle {
    font-size: 9px;
    letter-spacing: 0.1em;
  }

  .navbar-menu {
    display: none;
  }

  .nav-ellipsis-wrapper {
    display: inline-flex;
  }
}

@media (max-width: 560px) {
  .navbar-wrapper {
    padding: 0 12px;
  }

  .brand-subtitle,
  .user-label {
    display: none;
  }

  .brand {
    margin-right: 10px;
  }

  .user-chip {
    gap: 4px;
    padding: 5px 8px;
  }
}
</style>
