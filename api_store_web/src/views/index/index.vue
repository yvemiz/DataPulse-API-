<template>
  <div class="landing-page">
    <section class="hero-section">
      <div class="hero-copy">
        <span class="eyebrow">DataPulse Platform</span>
        <h1>把 API 能力、开发经验与社区连接起来</h1>
        <p>
          DataPulse 不只是一个接口市场。它把 API 展示、接入说明、论坛交流和创作者发布流程整合到一个连续体验里，
          让“发现能力、理解能力、使用能力、分享能力”在同一平台里完成闭环。
        </p>
        <div class="hero-pills">
          <span>API 市场</span>
          <span>论坛社区</span>
          <span>创作者发布</span>
          <span>个人中心</span>
        </div>
        <div class="hero-actions">
          <el-button type="primary" size="large" round @click="goTo('/Producation')">进入 API 市场</el-button>
          <el-button size="large" round @click="goTo('/Publish')">开始发布</el-button>
        </div>
      </div>

      <div class="hero-panel">
        <div class="panel-card pulse-card">
          <div class="pulse-grid">
            <div class="pulse-node primary">
              <span>API</span>
            </div>
            <div class="pulse-link"></div>
            <div class="pulse-node">
              <span>Forum</span>
            </div>
            <div class="pulse-link vertical"></div>
            <div class="pulse-node accent">
              <span>Publish</span>
            </div>
            <div class="pulse-link vertical right"></div>
            <div class="pulse-node soft">
              <span>Profile</span>
            </div>
          </div>
          <div class="panel-footer">
            <strong>一个平台，串起接口接入与社区协作</strong>
            <span>从发布、展示到交流反馈，形成持续增长的开发者生态。</span>
          </div>
        </div>
      </div>
    </section>

    <section class="stats-section">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <div class="stat-icon">
          <el-icon><component :is="item.icon" /></el-icon>
        </div>
        <div>
          <strong>{{ item.value }}</strong>
          <span>{{ item.label }}</span>
        </div>
      </div>
    </section>

    <section class="story-section">
      <div class="section-heading">
        <div>
          <span>Product Story</span>
          <h2>为什么这个项目有吸引力</h2>
        </div>
      </div>

      <div class="story-grid">
        <article class="story-card featured">
          <span class="story-tag">01</span>
          <h3>API 不再只是文档，而是可被理解的产品</h3>
          <p>
            用户在市场页看到的不只是接口名和调用地址，而是一套更完整的价值表达：简介、应用场景、请求参数、详细介绍和社区讨论，
            接口从“技术资源”变成“可被认知和选择的产品”。
          </p>
        </article>

        <article class="story-card">
          <span class="story-tag">02</span>
          <h3>论坛让能力沉淀成经验</h3>
          <p>
            开发者不仅可以发布接口，还能围绕接入实践、设计思路和鉴权策略发帖交流，让平台具备“内容增长”的生命力。
          </p>
        </article>

        <article class="story-card">
          <span class="story-tag">03</span>
          <h3>发布流程清晰，创作者更容易持续产出</h3>
          <p>
            从发布页到个人中心再到 API 管理页，整套体验围绕创作者设计，适合持续维护和迭代自己的接口资产。
          </p>
        </article>
      </div>
    </section>

    <section class="feature-section">
      <div class="section-heading">
        <div>
          <span>Core Capability</span>
          <h2>项目的三条核心体验主线</h2>
        </div>
      </div>

      <div class="feature-grid">
        <article v-for="item in features" :key="item.title" class="feature-card">
          <div class="feature-icon">
            <el-icon><component :is="item.icon" /></el-icon>
          </div>
          <h3>{{ item.title }}</h3>
          <p>{{ item.desc }}</p>
          <div class="feature-meta">
            <span>{{ item.meta }}</span>
          </div>
        </article>
      </div>
    </section>

    <section class="journey-section">
      <div class="section-heading">
        <div>
          <span>User Journey</span>
          <h2>一个自然流动的使用路径</h2>
        </div>
      </div>

      <div class="journey-track">
        <div v-for="step in journey" :key="step.title" class="journey-card">
          <div class="journey-index">{{ step.index }}</div>
          <h3>{{ step.title }}</h3>
          <p>{{ step.desc }}</p>
        </div>
      </div>
    </section>

    <section class="showcase-section">
      <div class="section-heading">
        <div>
          <span>Platform Value</span>
          <h2>这个平台适合什么样的场景</h2>
        </div>
      </div>

      <div class="showcase-grid">
        <article class="showcase-card">
          <h3>课程设计 / 毕设展示</h3>
          <p>适合展示“一个完整平台”的能力，而不是单点页面，能体现业务链路、用户角色和交互完整度。</p>
        </article>
        <article class="showcase-card">
          <h3>开发者产品原型</h3>
          <p>适合作为 API 商店、开放平台或开发者社区的原型项目，后续可以继续扩展审核、计费、订阅和运营能力。</p>
        </article>
        <article class="showcase-card">
          <h3>内容与技术结合的平台</h3>
          <p>把“工具价值”和“内容交流”放在一起，更容易让平台既有功能深度，也有用户活跃度。</p>
        </article>
      </div>
    </section>

    <section class="cta-section">
      <div class="cta-card">
        <div>
          <span class="eyebrow">Start Building</span>
          <h2>让接口被看见，也让创作者被看见</h2>
          <p>
            进入 API 市场发现能力，去论坛交流经验，或直接发布你的第一个 API，让这个平台真正开始流动起来。
          </p>
        </div>
        <div class="cta-actions">
          <el-button type="primary" size="large" round @click="goTo('/Producation')">浏览 API</el-button>
          <el-button size="large" round @click="goTo('/Forum')">进入论坛</el-button>
          <el-button size="large" round @click="goTo('/My')">查看个人中心</el-button>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import {
  ChatDotRound,
  Collection,
  Connection,
  DataAnalysis,
  Monitor,
  Promotion,
  Tickets
} from '@element-plus/icons-vue'

const router = useRouter()

const stats = [
  { label: '功能链路', value: '4 大模块', icon: DataAnalysis },
  { label: '内容形态', value: 'API + 帖子', icon: Collection },
  { label: '创作者入口', value: '统一发布', icon: Promotion },
  { label: '个人沉淀', value: '管理闭环', icon: Tickets }
]

const features = [
  {
    title: 'API 市场',
    desc: '用更产品化的方式展示接口能力，让请求方式、参数、场景和详细说明一起出现。',
    meta: '适合发现与选择',
    icon: Connection
  },
  {
    title: '论坛社区',
    desc: '把接口设计、开发实践和接入经验沉淀成讨论内容，让平台有持续更新的内容层。',
    meta: '适合交流与反馈',
    icon: ChatDotRound
  },
  {
    title: '创作者发布',
    desc: '从发布页到管理页都围绕创作者体验设计，便于长期维护自己的 API 资产。',
    meta: '适合生产与迭代',
    icon: Monitor
  }
]

const journey = [
  {
    index: '01',
    title: '发现',
    desc: '用户从产品介绍进入 API 市场，快速理解平台可以提供哪些能力。'
  },
  {
    index: '02',
    title: '理解',
    desc: '通过详情页、应用场景、请求参数和接口文档，更清楚地理解接口价值。'
  },
  {
    index: '03',
    title: '交流',
    desc: '在论坛里讨论鉴权、限流、设计经验，让技术问题变成可传播的内容。'
  },
  {
    index: '04',
    title: '发布',
    desc: '创作者把自己的接口和帖子发布出来，进入个人中心持续运营和管理。'
  }
]

const goTo = (path) => {
  router.push(path)
}
</script>

<style scoped>
.landing-page {
  --bg-soft: linear-gradient(145deg, #f8fafc 0%, #ffffff 48%, #f3f7ff 100%);
  --line-soft: #e8edf5;
  --text-main: #1f2937;
  --text-sub: #6b7280;
  --brand: #2563eb;
  --brand-dark: #1d4ed8;

  max-width: 1200px;
  margin: 90px auto 0;
  padding: 24px;
  min-height: calc(100vh - 140px);
  background: var(--bg-soft);
  border: 1px solid var(--line-soft);
  border-radius: 24px;
  box-shadow: 0 18px 50px rgba(25, 34, 56, 0.08);
}

.hero-section,
.story-section,
.feature-section,
.journey-section,
.showcase-section,
.cta-section {
  margin-top: 18px;
}

.hero-section {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(320px, 0.85fr);
  gap: 18px;
  align-items: stretch;
}

.hero-copy,
.hero-panel,
.story-card,
.feature-card,
.journey-card,
.showcase-card,
.cta-card,
.stat-card {
  background: rgba(255, 255, 255, 0.84);
  border: 1px solid #e5ebf4;
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.hero-copy {
  padding: 30px 28px;
}

.eyebrow {
  display: inline-block;
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: var(--brand);
  font-weight: 700;
}

.hero-copy h1 {
  margin: 10px 0 12px;
  font-size: 42px;
  line-height: 1.15;
  color: var(--text-main);
}

.hero-copy p {
  margin: 0;
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-sub);
  max-width: 620px;
}

.hero-pills {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 18px;
}

.hero-pills span {
  padding: 6px 12px;
  font-size: 13px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
}

.hero-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-top: 24px;
}

.hero-panel {
  position: relative;
  overflow: hidden;
  padding: 22px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.12), transparent 40%),
    linear-gradient(180deg, rgba(255, 255, 255, 0.94), rgba(248, 251, 255, 0.92));
}

.pulse-card {
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  height: 100%;
  min-height: 100%;
}

.pulse-grid {
  display: grid;
  grid-template-columns: 1fr 32px 1fr;
  grid-template-rows: auto 34px auto;
  align-items: center;
  justify-items: center;
  margin-top: 8px;
}

.pulse-node {
  width: 128px;
  min-height: 92px;
  padding: 18px 14px;
  display: grid;
  place-items: center;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  color: var(--text-main);
  background: #ffffff;
  border: 1px solid #dfe7f3;
  border-radius: 22px;
  box-shadow: 0 12px 24px rgba(31, 41, 55, 0.08);
}

.pulse-node.primary {
  background: linear-gradient(135deg, #eff6ff, #ffffff);
}

.pulse-node.accent {
  color: #ffffff;
  background: linear-gradient(135deg, var(--brand), var(--brand-dark));
  border-color: transparent;
}

.pulse-node.soft {
  background: linear-gradient(135deg, #f8fbff, #ffffff);
}

.pulse-link {
  width: 100%;
  height: 4px;
  border-radius: 999px;
  background: linear-gradient(90deg, #bfd0f2, #2563eb);
}

.pulse-link.vertical {
  width: 4px;
  height: 100%;
  border-radius: 999px;
  background: linear-gradient(180deg, #bfd0f2, #2563eb);
}

.pulse-link.vertical.right {
  grid-column: 3;
}

.panel-footer {
  margin-top: 26px;
  padding: 18px;
  border-radius: 18px;
  background: #f8fbff;
  border: 1px solid #e7edf6;
}

.panel-footer strong {
  display: block;
  font-size: 17px;
  line-height: 1.4;
  color: var(--text-main);
}

.panel-footer span {
  display: block;
  margin-top: 8px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--text-sub);
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.stat-card:hover,
.story-card:hover,
.feature-card:hover,
.journey-card:hover,
.showcase-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 24px rgba(37, 99, 235, 0.12);
}

.stat-icon {
  display: grid;
  place-items: center;
  width: 42px;
  height: 42px;
  color: #ffffff;
  background: linear-gradient(120deg, var(--brand), var(--brand-dark));
  border-radius: 14px;
  box-shadow: 0 10px 20px rgba(37, 99, 235, 0.24);
}

.stat-card strong {
  display: block;
  font-size: 22px;
  line-height: 1.2;
  color: var(--text-main);
}

.stat-card span {
  display: block;
  margin-top: 3px;
  font-size: 13px;
  line-height: 1.4;
  color: var(--text-sub);
}

.section-heading {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14px;
}

.section-heading span {
  font-size: 12px;
  line-height: 1.4;
  letter-spacing: 0.04em;
  color: #7a8699;
}

.section-heading h2 {
  margin: 2px 0 0;
  font-size: 24px;
  line-height: 1.3;
  color: var(--text-main);
}

.story-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr 1fr;
  gap: 14px;
}

.story-card,
.feature-card,
.journey-card,
.showcase-card {
  padding: 20px;
  transition: transform 0.22s ease, box-shadow 0.22s ease;
}

.story-card.featured {
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.1), transparent 45%),
    rgba(255, 255, 255, 0.92);
}

.story-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 42px;
  height: 28px;
  padding: 0 10px;
  border-radius: 999px;
  background: #eff6ff;
  color: var(--brand);
  font-size: 12px;
  font-weight: 700;
}

.story-card h3,
.feature-card h3,
.journey-card h3,
.showcase-card h3 {
  margin: 16px 0 8px;
  font-size: 20px;
  line-height: 1.4;
  color: var(--text-main);
}

.story-card p,
.feature-card p,
.journey-card p,
.showcase-card p {
  margin: 0;
  font-size: 14px;
  line-height: 1.75;
  color: var(--text-sub);
}

.feature-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.feature-icon {
  display: grid;
  place-items: center;
  width: 46px;
  height: 46px;
  border-radius: 16px;
  background: linear-gradient(120deg, #eff6ff, #dbeafe);
  color: var(--brand);
}

.feature-meta {
  margin-top: 14px;
}

.feature-meta span {
  padding: 6px 12px;
  font-size: 12px;
  line-height: 1.35;
  color: #4b5563;
  background: #eef2f8;
  border: 1px solid #e0e7f1;
  border-radius: 999px;
}

.journey-track {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 14px;
}

.journey-index {
  width: 42px;
  height: 42px;
  display: grid;
  place-items: center;
  border-radius: 14px;
  background: linear-gradient(120deg, var(--brand), var(--brand-dark));
  color: #ffffff;
  font-size: 15px;
  font-weight: 700;
}

.showcase-grid {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 14px;
}

.cta-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18px;
  padding: 24px;
  background:
    radial-gradient(circle at top right, rgba(37, 99, 235, 0.12), transparent 40%),
    rgba(255, 255, 255, 0.9);
}

.cta-card h2 {
  margin: 8px 0 10px;
  font-size: 30px;
  line-height: 1.25;
  color: var(--text-main);
}

.cta-card p {
  margin: 0;
  max-width: 620px;
  font-size: 14px;
  line-height: 1.75;
  color: var(--text-sub);
}

.cta-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  justify-content: flex-end;
}

@media (max-width: 1100px) {
  .hero-section,
  .story-grid,
  .feature-grid,
  .showcase-grid {
    grid-template-columns: 1fr;
  }

  .journey-track {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .cta-card {
    flex-direction: column;
    align-items: flex-start;
  }

  .cta-actions {
    justify-content: flex-start;
  }
}

@media (max-width: 768px) {
  .landing-page {
    padding: 18px;
    border-radius: 18px;
  }

  .hero-copy {
    padding: 22px 20px;
  }

  .hero-copy h1 {
    font-size: 30px;
  }

  .hero-actions,
  .cta-actions {
    width: 100%;
    flex-direction: column;
  }

  .hero-actions .el-button,
  .cta-actions .el-button {
    width: 100%;
    margin-left: 0;
  }

  .stats-section,
  .journey-track {
    grid-template-columns: 1fr;
  }

  .hero-stats {
    min-width: 0;
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .landing-page {
    padding: 12px;
    margin-top: 74px;
  }

  .hero-copy,
  .story-card,
  .feature-card,
  .journey-card,
  .showcase-card,
  .cta-card {
    padding: 16px;
    border-radius: 18px;
  }

  .hero-copy h1 {
    font-size: 26px;
  }

  .section-heading,
  .cta-card {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>
