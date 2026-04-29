<template>
  <div>
    <section class="heat-section">
      <h3>热度转换</h3>
      <p>将内容点转换为热度，提高产出倍率</p>
      <div class="convert-form">
        <input 
          type="number" 
          v-model.number="convertAmount" 
          placeholder="输入转换数量"
          min="1"
        />
        <button 
          @click="handleConvert" 
          :disabled="contentPoints < convertAmount || convertAmount <= 0"
        >
          转换为热度
        </button>
      </div>
    </section>
    
    <section class="production-section">
      <h3>生产线</h3>
      <div class="production-list">
        <div 
          v-for="unit in productionUnits" 
          :key="unit.type"
          class="production-item"
          :class="{ affordable: contentPoints >= unit.cost }"
        >
          <div class="unit-info">
            <div class="unit-name">{{ getUnitName(unit.type) }}</div>
            <div class="unit-details">
              <span>数量: {{ unit.count }}</span>
              <span>产出: {{ formatNumber(unit.baseOutput) }}/s</span>
              <span>总产出: {{ formatNumber(unit.baseOutput * unit.count) }}/s</span>
            </div>
          </div>
          <button 
            class="buy-button"
            @click="$emit('buy', unit.type)"
            :disabled="contentPoints < unit.cost"
          >
            购买 ({{ formatNumber(unit.cost) }})
          </button>
        </div>
      </div>
    </section>
  </div>
</template>

<script>
import { ref } from 'vue'

export default {
  name: 'ProductionLine',
  props: {
    productionUnits: {
      type: Array,
      required: true
    },
    contentPoints: {
      type: Number,
      required: true
    }
  },
  setup(props, { emit }) {
    const convertAmount = ref(0)
    
    const getUnitName = (type) => {
      const names = {
        short: '短内容生产线',
        long: '长内容生产线',
        topic: '话题生产线'
      }
      return names[type] || type
    }
    
    const formatNumber = (num) => {
      if (num >= 1000000) {
        return (num / 1000000).toFixed(2) + 'M'
      } else if (num >= 1000) {
        return (num / 1000).toFixed(2) + 'K'
      }
      return num.toFixed(1)
    }
    
    const handleConvert = () => {
      if (convertAmount.value > 0 && props.contentPoints >= convertAmount.value) {
        emit('convert-heat', convertAmount.value)
        convertAmount.value = 0
      }
    }
    
    return {
      convertAmount,
      getUnitName,
      formatNumber,
      handleConvert
    }
  }
}
</script>
