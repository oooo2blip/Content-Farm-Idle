<template>
  <div class="game-container">
    <Header 
      :content-points="gameState.contentPoints" 
      :heat="gameState.heat"
      :multiplier="gameState.multiplier"
      :total-output="gameState.totalOutput"
    />
    
    <ClickButton 
      :multiplier="gameState.multiplier"
      @click="handleClick"
    />
    
    <ProductionLine 
      :production-units="gameState.productionUnits"
      :content-points="gameState.contentPoints"
      @buy="handleBuy"
      @convert-heat="handleConvertHeat"
    />
    
    <div v-if="offlineNotification.show" class="offline-notification">
      <p>离线期间获得了 {{ formatNumber(offlineNotification.earnings) }} 内容点</p>
      <button @click="closeNotification">关闭</button>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import Header from './components/Header.vue'
import ClickButton from './components/ClickButton.vue'
import ProductionLine from './components/ProductionLine.vue'

export default {
  name: 'App',
  components: {
    Header,
    ClickButton,
    ProductionLine
  },
  setup() {
    const gameState = ref({
      contentPoints: 0,
      heat: 0,
      multiplier: 1,
      totalOutput: 0,
      productionUnits: []
    })
    
    const offlineNotification = ref({
      show: false,
      earnings: 0
    })
    
    let updateInterval = null
    
    const fetchGameState = async () => {
      try {
        const response = await axios.get('/api/game/state')
        gameState.value = response.data
      } catch (error) {
        console.error('Failed to fetch game state:', error)
      }
    }
    
    const calculateOfflineEarnings = async () => {
      try {
        const response = await axios.post('/api/game/offline-earnings')
        const data = response.data
        gameState.value = data
        
        if (data.hasOfflineEarnings) {
          offlineNotification.value = {
            show: true,
            earnings: data.offlineEarnings
          }
        }
      } catch (error) {
        console.error('Failed to calculate offline earnings:', error)
      }
    }
    
    const handleClick = async () => {
      try {
        const response = await axios.post('/api/game/click')
        gameState.value = response.data
      } catch (error) {
        console.error('Failed to click:', error)
      }
    }
    
    const handleBuy = async (unitType) => {
      try {
        const response = await axios.post(`/api/game/buy/${unitType}`)
        gameState.value = response.data
      } catch (error) {
        console.error('Failed to buy unit:', error)
      }
    }
    
    const handleConvertHeat = async (amount) => {
      try {
        const response = await axios.post(`/api/game/convert-heat?amount=${amount}`)
        gameState.value = response.data
      } catch (error) {
        console.error('Failed to convert heat:', error)
      }
    }
    
    const closeNotification = () => {
      offlineNotification.value.show = false
    }
    
    const updateGame = async () => {
      try {
        const response = await axios.post('/api/game/update')
        gameState.value = response.data
      } catch (error) {
        console.error('Failed to update game:', error)
      }
    }
    
    const formatNumber = (num) => {
      if (num >= 1000000) {
        return (num / 1000000).toFixed(2) + 'M'
      } else if (num >= 1000) {
        return (num / 1000).toFixed(2) + 'K'
      }
      return num.toFixed(1)
    }
    
    onMounted(async () => {
      await calculateOfflineEarnings()
      
      updateInterval = setInterval(() => {
        updateGame()
      }, 1000)
    })
    
    onUnmounted(() => {
      if (updateInterval) {
        clearInterval(updateInterval)
      }
    })
    
    return {
      gameState,
      offlineNotification,
      handleClick,
      handleBuy,
      handleConvertHeat,
      closeNotification,
      formatNumber
    }
  }
}
</script>
