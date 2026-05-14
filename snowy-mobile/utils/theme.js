import store from '@/store'

export const getThemeClass = () => {
    return store.getters.isDarkMode ? 'dark-mode' : ''
}

export const applyThemeChrome = (mode = store.getters.themeMode) => {
    const dark = mode === 'dark'
    uni.setNavigationBarColor({
        frontColor: dark ? '#ffffff' : '#000000',
        backgroundColor: dark ? '#0f172a' : '#eef6ff'
    })
}

export const toggleThemeMode = () => {
    const nextMode = store.getters.isDarkMode ? 'light' : 'dark'
    store.commit('SET_themeMode', nextMode)
    applyThemeChrome(nextMode)
    return nextMode
}
