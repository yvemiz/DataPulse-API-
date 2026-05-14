import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import './style.css'
import App from './App.vue'
import { createPinia } from 'pinia'
import axios from 'axios'
import router from './router/index'


const app = createApp(App);
const pinia = createPinia()
app.use(pinia).use(router).use(ElementPlus)

app.config.globalProperties.$http = axios;
app.mount('#app')
