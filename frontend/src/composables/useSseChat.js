import { computed, nextTick, onBeforeUnmount, ref } from 'vue'
import { createSseUrl } from '../services/api'

export function useSseChat({ endpoint, needsChatId = false }) {
  const messages = ref([])
  const draft = ref('')
  const isStreaming = ref(false)
  const error = ref('')
  const chatId = ref(needsChatId ? crypto.randomUUID() : '')
  let source = null

  const canSend = computed(() => draft.value.trim().length > 0 && !isStreaming.value)

  function closeStream() {
    source?.close()
    source = null
    isStreaming.value = false
  }

  function send() {
    const text = draft.value.trim()
    if (!text || isStreaming.value) return

    error.value = ''
    draft.value = ''
    messages.value.push({ role: 'user', content: text })
    messages.value.push({ role: 'assistant', content: '', streaming: true })
    // 从响应式数组中取出代理对象，确保 SSE 分片到达时界面实时更新。
    const assistant = messages.value[messages.value.length - 1]
    isStreaming.value = true

    const params = { message: text }
    if (needsChatId) params.chatId = chatId.value
    source = new EventSource(createSseUrl(endpoint, params))

    source.onmessage = (event) => {
      if (event.data === '[DONE]') {
        assistant.streaming = false
        closeStream()
        return
      }
      assistant.content += event.data
      nextTick(() => window.dispatchEvent(new Event('chat-updated')))
    }
    source.onerror = () => {
      assistant.streaming = false
      if (!assistant.content) error.value = '连接后端失败，请确认 Spring Boot 已启动。'
      closeStream()
    }
  }

  function clearMessages() {
    closeStream()
    messages.value = []
    error.value = ''
  }

  onBeforeUnmount(closeStream)
  return { messages, draft, isStreaming, error, chatId, canSend, send, clearMessages }
}
