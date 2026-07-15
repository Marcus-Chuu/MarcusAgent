<template>
  <ChatPage v-model:draft="chat.draft" title="AI 恋爱大师" icon="heart" accent="rose" greeting="今天想聊聊什么？" description="不评判、不打断，先从你此刻的感受开始。" placeholder="说说最近发生的事…" :prompts="['我不知道该不该主动联系他', '我们最近总是吵架', '如何自然地表达喜欢']" v-bind="chat" />
</template>

<script setup>
import ChatPage from '../components/ChatPage.vue'
import { reactive } from 'vue'
import { useSseChat } from '../composables/useSseChat'
const chat = reactive(useSseChat({ endpoint: '/ai/love_app/chat/sse', needsChatId: true }))
</script>
