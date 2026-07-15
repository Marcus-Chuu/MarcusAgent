<template>
  <ChatPage v-model:draft="chat.draft" title="AI 超级智能体" icon="sparkles" accent="cyan" greeting="准备好开始了吗？" description="告诉我你的目标，我会帮你拆解、执行并交付结果。" placeholder="描述你想完成的任务…" :prompts="['帮我制定一个学习计划', '分析这段文字的重点', '把这个想法拆成执行步骤']" v-bind="chat" />
</template>

<script setup>
import ChatPage from '../components/ChatPage.vue'
import { reactive } from 'vue'
import { useSseChat } from '../composables/useSseChat'
const chat = reactive(useSseChat({ endpoint: '/ai/manus/chat' }))
</script>
