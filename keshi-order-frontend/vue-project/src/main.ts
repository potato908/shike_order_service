import { createApp } from 'vue';   // 导入vue
import ElementPlus from 'element-plus';   // 导入element-plus
import zhCn from 'element-plus/es/locale/lang/zh-cn';   // 组件中文语言包（分页、日期等文案）
import 'element-plus/dist/index.css';    // 导入element-plus的样式
import App from './App.vue';   // 导入app.vue
import router from '@/router/index.ts';
import { createPinia } from 'pinia'

const app = createApp(App);      // 创建应用实例
const pinia = createPinia();

app.use(pinia)
app.use(ElementPlus);    // 使用element-plus
app.use(router);
app.mount('#app');     // 控制html元素