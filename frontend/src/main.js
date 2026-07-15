import { createApp } from 'vue'
import { createRouter, createWebHistory } from 'vue-router'
import App from './App.vue'
import HomeView from './views/HomeView.vue'
import LoveChatView from './views/LoveChatView.vue'
import ManusChatView from './views/ManusChatView.vue'
import './styles.css'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/love', name: 'love', component: LoveChatView },
    { path: '/manus', name: 'manus', component: ManusChatView }
  ]
})

createApp(App).use(router).mount('#app')
