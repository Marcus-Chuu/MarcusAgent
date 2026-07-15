<template>
  <main class="chat-shell">
    <header class="chat-topbar">
      <button class="back-button" aria-label="返回首页" @click="$router.push('/')"><IconArrowLeft /></button>
      <div class="agent-heading">
        <div class="agent-avatar" :class="accent"><component :is="AgentIcon" /></div>
        <div>
          <p class="eyebrow">Marcus AI 工作台</p>
          <h1>{{ title }}</h1>
        </div>
      </div>
      <div class="topbar-actions">
        <span class="online-status"><IconCircleFilled /> 在线</span>
        <button class="clear-button" @click="clearMessages">清空</button>
      </div>
    </header>

    <section ref="scrollArea" class="conversation" aria-live="polite">
      <div v-if="messages.length === 0" class="empty-state">
        <div class="empty-icon" :class="accent"><component :is="AgentIcon" /></div>
        <h2>{{ greeting }}</h2>
        <p>{{ description }}</p>
        <div class="prompt-row">
          <button v-for="prompt in prompts" :key="prompt" @click="draft = prompt">{{ prompt }}</button>
        </div>
      </div>
      <article v-for="(message, index) in messages" :key="index" class="message-row" :class="message.role">
        <div v-if="message.role === 'assistant'" class="message-avatar" :class="accent"><component :is="AgentIcon" /></div>
        <div class="message-bubble">
          <span class="message-label">{{ message.role === 'user' ? '你' : title }}</span>
          <p v-if="message.content">{{ message.content }}</p>
          <span v-else class="typing"><i /><i /><i /></span>
          <span v-if="message.streaming" class="streaming-caret" />
        </div>
        <div v-if="message.role === 'user'" class="message-avatar user-avatar"><IconUser /></div>
      </article>
      <p v-if="error" class="error-banner">{{ error }}</p>
    </section>

    <footer class="composer-wrap">
      <div v-if="chatId" class="session-id">会话 ID <code>{{ chatId }}</code></div>
      <form class="composer" @submit.prevent="send">
        <textarea v-model="draft" rows="1" :placeholder="placeholder" :disabled="isStreaming" @keydown.enter.exact.prevent="send" />
        <button class="send-button" :class="accent" type="submit" :disabled="!canSend" aria-label="发送"><IconArrowUp /></button>
      </form>
      <p class="composer-hint">Enter 发送 · Shift + Enter 换行</p>
    </footer>
  </main>
</template>

<script setup>
import { computed, nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { IconArrowLeft, IconArrowUp, IconCircleFilled, IconHeart, IconSparkles, IconUser } from '@tabler/icons-vue'

const props = defineProps({
  title: { type: String, required: true },
  icon: { type: String, default: 'sparkles' },
  accent: { type: String, default: 'violet' },
  greeting: { type: String, required: true },
  description: { type: String, required: true },
  placeholder: { type: String, required: true },
  prompts: { type: Array, default: () => [] },
  messages: { type: Array, required: true },
  chatId: { type: String, default: '' },
  isStreaming: Boolean,
  error: { type: String, default: '' },
  canSend: Boolean,
  send: { type: Function, required: true },
  clearMessages: { type: Function, required: true }
})

const draft = defineModel('draft', { type: String, default: '' })
const AgentIcon = computed(() => props.icon === 'heart' ? IconHeart : IconSparkles)
const scrollArea = ref(null)
const scrollToBottom = () => nextTick(() => { if (scrollArea.value) scrollArea.value.scrollTop = scrollArea.value.scrollHeight })
watch(() => props.messages.map((item) => item.content).join(''), scrollToBottom)
onMounted(() => window.addEventListener('chat-updated', scrollToBottom))
onUnmounted(() => window.removeEventListener('chat-updated', scrollToBottom))
</script>
