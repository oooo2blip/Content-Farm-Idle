<template>
  <section class="click-section">
    <p>每次点击获得 {{ formatNumber(multiplier) }} 内容点</p>
    <button class="click-button" @click="$emit('click')">
      生成内容
    </button>
  </section>
</template>

<script>
export default {
  name: 'ClickButton',
  props: {
    multiplier: {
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
