<template>
  <header class="header">
    <h1>内容农场放置系统</h1>
    <div class="stats">
      <div class="stat-item">
        <div class="stat-label">内容点</div>
        <div class="stat-value">{{ formatNumber(contentPoints) }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">热度</div>
        <div class="stat-value">{{ formatNumber(heat) }}</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">产出倍率</div>
        <div class="stat-value">{{ multiplier.toFixed(2) }}x</div>
      </div>
      <div class="stat-item">
        <div class="stat-label">每秒产出</div>
        <div class="stat-value">{{ formatNumber(totalOutput * multiplier) }}/s</div>
      </div>
    </div>
  </header>
</template>

<script>
export default {
  name: 'Header',
  props: {
    contentPoints: {
      type: Number,
      required: true
    },
    heat: {
      type: Number,
      required: true
    },
    multiplier: {
      type: Number,
      required: true
    },
    totalOutput: {
      type: Number,
      required: true
    }
  },
  methods: {
    formatNumber(num) {
      if (num >= 1000000) {
        return (num / 1000000).toFixed(2) + 'M'
      } else if (num >= 1000) {
        return (num / 1000).toFixed(2) + 'K'
      }
      return num.toFixed(1)
    }
  }
}
</script>
