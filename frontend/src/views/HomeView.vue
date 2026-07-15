<template>
  <main class="home-shell">
    <section class="home-canvas">
      <header class="home-header">
        <RouterLink class="brand" to="/" aria-label="Marcus AI 首页">
          <img src="../assets/marcus-logo-optimized.png" alt="" />
          <strong>Marcus AI</strong>
        </RouterLink>
        <span class="header-divider" aria-hidden="true" />
        <p>欢迎回来，Marcus</p>
      </header>

      <div class="home-content">
        <section class="home-hero">
          <h1>选择你的 <em>AI</em> 伙伴</h1>
          <p>选择一个应用开始对话，每一场交流，都将成为一次更好的思考。</p>
        </section>

        <nav class="app-grid" aria-label="AI 应用">
          <RouterLink class="app-card love-card" to="/love">
            <span class="card-icon" aria-hidden="true"><IconHeart :stroke="1.5" /></span>
            <div class="card-copy">
              <h2>AI 恋爱大师</h2>
              <p>倾听你的情绪，陪你理清关系中的每一个瞬间。</p>
            </div>
            <span class="card-link">开始对话 <IconArrowRight :stroke="1.8" /></span>
          </RouterLink>

          <RouterLink class="app-card manus-card" to="/manus">
            <span class="card-icon" aria-hidden="true"><IconSparkles :stroke="1.5" /></span>
            <div class="card-copy">
              <h2>AI 超级智能体</h2>
              <p>你的全能助手，帮你探索、分析并解决各种问题。</p>
            </div>
            <span class="card-link">开始对话 <IconArrowRight :stroke="1.8" /></span>
          </RouterLink>
        </nav>
      </div>

      <footer class="home-footer">
        <span><IconCircleFilled aria-hidden="true" /> 所有系统运行正常</span>
      </footer>
    </section>
  </main>
</template>

<script setup>
import { IconArrowRight, IconCircleFilled, IconHeart, IconSparkles } from '@tabler/icons-vue'
</script>
