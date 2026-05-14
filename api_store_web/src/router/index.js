import { createRouter, createWebHistory } from "vue-router";
import Index from "../views/index/index.vue";
import Forum from "../views/Forum/index.vue";
import Message from "../views/message/index.vue";
import Producation from "../views/producation/index.vue";
import Login from "../views/login/index.vue";
import My from "../views/my/index.vue";
import Publish from "../views/publish/index.vue";
import ProducationDetail from "../views/producation/components/detail/metadata_detail.vue";
import ForumDetail from "../views/Forum/components/detail.vue";
import ApiManage from "../views/my/apiManage.vue";
import PostManage from "../views/my/postManage.vue";
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const router = createRouter({
    // 路由工作模式（下文详解）
    history: createWebHistory(),
    // 路由规则：path 与组件的映射
    routes: [
        { path: '/', component: Index },
        { path: '/Producation', component: Producation },
        { path: '/Forum', component: Forum },
        { path: '/Forum/:id', component: ForumDetail },
        { path: '/Message', component: Message, meta: { requiresAuth: true } },
        { path: '/My', component: My, meta: { requiresAuth: true } },
        { path: '/My/api/:id', component: ApiManage, meta: { requiresAuth: true } },
        { path: '/My/post/:id', component: PostManage, meta: { requiresAuth: true } },
        { path: '/Login', component: Login, meta: { hideNavbar: true } },
        { path: '/Publish', component: Publish, meta: { requiresAuth: true } },
        { path: '/Producation/:id', component: ProducationDetail },

    ]


})

router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    const isLogin = !!userStore.token

    if (to.path === '/Login' && isLogin) {
        next('/')
        return
    }

    if (to.meta?.requiresAuth && !isLogin) {
        ElMessage.warning('请先登录后再继续操作')
        next({
            path: '/Login',
            query: {
                redirect: to.fullPath
            }
        })
        return
    }

    next()
})

export default router
