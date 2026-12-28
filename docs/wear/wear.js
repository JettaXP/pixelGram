(() => {
  const root = document.documentElement
  function preference(key, fallback) {
    try { return localStorage.getItem('wear.' + key) || fallback } catch { return fallback }
  }
  function save(key, value) {
    try { localStorage.setItem('wear.' + key, value) } catch { /* Private browsing */ }
  }
  root.dataset.theme = preference('theme', matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark')
  root.lang = preference('lang', navigator.language.startsWith('ru') ? 'ru' : 'en')

  document.addEventListener('DOMContentLoaded', () => {
    const language = document.querySelector('#language')
    const theme = document.querySelector('#theme')
    const swap = document.querySelector('#swap')
    const screen = document.querySelector('#watch-screen')
    const labels = [...document.querySelectorAll('[data-ru]')].map(node => [node, node.textContent])
    const englishTitle = document.title
    let chat = false
    const label = (en, ru) => root.lang === 'ru' ? ru : en

    function updateTheme() {
      const dark = root.dataset.theme === 'dark'
      theme.title = dark ? label('Light theme', 'Светлая тема') : label('Dark theme', 'Тёмная тема')
      theme.setAttribute('aria-label', theme.title)
      document.querySelector('meta[name="theme-color"]').content = dark ? '#141218' : '#fef7ff'
    }
    function updateChat() {
      screen.src = chat ? 'wear-chat.png?v=oled1' : 'wear-chats.png?v=oled1'
      screen.alt = chat ? label('Saved Messages demo conversation', 'Демочат «Избранное»') : label('Demo chat list', 'Список демочатов')
      swap.textContent = chat ? label('Back to chats', 'К списку чатов') : label('Open demo chat', 'Открыть демочат')
    }
    function updateLanguage() {
      document.title = label(englishTitle, 'pixelGram · Чаты на запястье')
      language.textContent = label('RU', 'EN')
      language.title = label('Русский', 'English')
      language.setAttribute('aria-label', language.title)
      document.querySelector('nav').setAttribute('aria-label', label('Platforms', 'Платформы'))
      document.querySelector('.tiles').setAttribute('aria-label', label('Designed for your watch', 'Для ваших часов'))
      document.querySelector('.watch img').alt = label('Pixel Watch with an obsidian Active Band', 'Pixel Watch с чёрным ремешком Active Band')
      for (const [node, en] of labels) node.textContent = label(en, node.dataset.ru)
      updateChat()
      updateTheme()
    }
    language.onclick = () => {
      root.lang = label('ru', 'en')
      save('lang', root.lang)
      updateLanguage()
    }
    theme.onclick = () => {
      root.dataset.theme = root.dataset.theme === 'dark' ? 'light' : 'dark'
      save('theme', root.dataset.theme)
      updateTheme()
    }
    swap.onclick = () => { chat = !chat; updateChat() }
    updateLanguage()
  })
})()
