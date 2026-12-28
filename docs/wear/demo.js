(() => {
  const watch = document.querySelector('#watch-screen')
  const lang = (en, ru) => document.documentElement.lang === 'ru' ? ru : en
  const rooms = [
    ['Saved Messages','Избранное','#278bdb','bookmark',[
      ['A note for later','Заметка на потом'],['Saturday · 10:30','Суббота · 10:30'],['Charge the watch','Зарядить часы'],['Bring the camera','Взять камеру'],['Train at 11:15','Поезд в 11:15']]],
    ['pixelGram','pixelGram','#427655','plane',[
      ['Welcome to your watch!','Привет с часов!'],['Try scrolling up.','Попробуйте прокрутить вверх.'],['Tap Aa to write.','Нажмите Aa, чтобы написать.'],['Swipe right to go back.','Свайп вправо — назад.']]],
    ['Alex','Алекс','#7355be','A',[
      ['Fancy a walk?','Пойдём гулять?'],['Sure! Where?','Да! Куда?',true],['Meet at the park?','Встретимся в парке?'],['At the café.','У кафе.',true],['See you soon!','До встречи!']]],
    ['Sunday ride','Велопрогулка','#b4546f','🚲',[
      ['Same trail?','Тот же маршрут?'],['Let’s ride by the river.','Поехали вдоль реки.',true],['I’ll bring coffee.','Возьму кофе.']]],
    ['Mia','Мия','#008375','M',[['Look up!','Посмотри вверх!'],['The moon is out 🌙','Уже видно луну 🌙']]],
    ['Design club','Дизайн-клуб','#c6642d','D',[['New icons are ready','Иконки готовы'],['Love that blue','Классный синий',true],['Thanks!','Спасибо!']]]
  ]
  const icons = {
    bookmark:'M6 3H18V22L12 18L6 22Z',
    plane:'M2 11L22 3L16 22L10 15L18 7L8 14Z',
    mic:'M9 5a3 3 0 0 1 6 0v7a3 3 0 0 1-6 0ZM5 11h2a5 5 0 0 0 10 0h2a7 7 0 0 1-6 7v4h-2v-4a7 7 0 0 1-6-7Z'
  }
  const motion = matchMedia('(prefers-reduced-motion: reduce)')
  let current = null, draft = '', drag = null, blockClick = false
  let list, chat, editor, listScroll, chatScroll
  const saved = new Map()
  function el(parent, tag, cls, text) {
    const node = document.createElement(tag)
    node.className = cls
    if (text !== undefined) node.textContent = text
    parent.append(node)
    return node
  }
  function button(parent, cls, text, click) {
    const node = el(parent, 'button', cls, text)
    node.type = 'button'
    node.onclick = click
    return node
  }
  function symbol(parent, name) {
    if (!icons[name]) { parent.textContent = name; return }
    const svg = document.createElementNS('http://www.w3.org/2000/svg','svg')
    svg.setAttribute('viewBox','0 0 24 24')
    const path = document.createElementNS(svg.namespaceURI,'path')
    path.setAttribute('d',icons[name])
    svg.append(path)
    parent.append(svg)
  }
  function paintList() {
    const top = listScroll.scrollTop
    listScroll.replaceChildren()
    rooms.forEach(([en,ru,color,avatar,history],i) => {
      const row = button(listScroll,'row','',()=>open(i))
      const face = el(row,'span','face')
      face.style.background = color
      symbol(face,avatar)
      const words = el(row,'span','words')
      el(words,'b','',lang(en,ru))
      el(words,'small','',lang(...history.at(-1)))
      if (i === 2 && !saved.has(i)) el(row,'span','count','2')
    })
    listScroll.scrollTop = top
  }
  function slide(node, start, end, done) {
    node.getAnimations().forEach(a=>a.cancel())
    const animation = node.animate([start,end],{duration:motion.matches?0:220,easing:'cubic-bezier(.2,0,0,1)'})
    animation.onfinish = done
  }
  function renderMessages() {
    chatScroll.replaceChildren()
    for (const [en,ru,mine] of rooms[current][4]) el(chatScroll,'div','bubble'+(mine || current===0?' mine':''),lang(en,ru))
    chatScroll.scrollTop = chatScroll.scrollHeight
  }
  function open(id, animate = true) {
    current = id
    saved.set(id,true)
    list.inert = true
    chat = el(watch,'div','pane chat')
    chatScroll = el(chat,'div','scroller')
    const pill = el(chat,'div','chat-pill')
    const face = el(pill,'span','face')
    face.style.background = rooms[id][2]
    symbol(face,rooms[id][3])
    el(pill,'b','',lang(...rooms[id]))
    const scroll = chatScroll
    let previous = 0, timer
    function reveal() {
      pill.classList.add('visible')
      clearTimeout(timer)
      timer = setTimeout(()=>pill.classList.remove('visible'),1000)
    }
    scroll.addEventListener('scroll',()=>{
      if (scroll.scrollTop < previous || pill.classList.contains('visible')) reveal()
      previous = scroll.scrollTop
    })
    scroll.addEventListener('wheel',e=>{ if (e.deltaY < 0) reveal() },{passive:true})
    scroll.showTitle = reveal
    const bar = el(chat,'div','bar')
    button(bar,'','Aa',compose).setAttribute('aria-label',lang('Write message','Написать сообщение'))
    const mic = button(bar,'','',null)
    mic.disabled = true
    mic.setAttribute('aria-label',lang('Recording unavailable','Запись недоступна'))
    symbol(mic,'mic')
    renderMessages()
    previous = scroll.scrollTop
    if (animate) slide(chat,{transform:'translateX(65%) scale(.75)',opacity:0},{transform:'none',opacity:1})
  }
  function compose() {
    chat.inert = true
    editor = el(watch,'form','pane editor')
    el(editor,'label','',lang('Message','Сообщение')).htmlFor = 'demo-input'
    const input = el(editor,'input','')
    input.id='demo-input'
    input.autocomplete='off'
    input.maxLength=500
    input.value=draft
    const buttons = el(editor,'div','')
    button(buttons,'',lang('Cancel','Отмена'),back)
    const send = el(buttons,'button','',lang('Send','Отправить'))
    send.type='submit'
    input.oninput=()=>{draft=input.value;send.disabled=!draft.trim()}
    input.oninput()
    editor.onsubmit=e=>{
      e.preventDefault()
      const text = input.value.trim()
      if (!text) return
      rooms[current][4].push([text,text,true])
      back()
      renderMessages()
    }
    input.focus({preventScroll:true})
  }
  function back() {
    drag=null
    if (editor) {
      editor.remove()
      editor=null
      draft=''
      chat.inert=false
    } else if (chat) {
      const old = chat
      old.inert=true
      chat=null
      current=null
      paintList()
      list.inert=false
      slide(old,{transform:old.style.transform||'none',opacity:1},{transform:'translateX(80%) scale(.5)',opacity:0},()=>old.remove())
    }
  }
  watch.addEventListener('keydown',e=>{if(e.key==='Escape')back()})
  watch.addEventListener('wheel',e=>{
    if (e.target.closest('.scroller')) return
    e.preventDefault()
    if (!editor) (chatScroll && chat ? chatScroll : listScroll).scrollTop += e.deltaY
  },{passive:false})
  watch.addEventListener('pointerdown',e=>{
    blockClick=false
    if(!e.isPrimary || e.button!==0 || e.target.closest('input'))return
    const scroller = chat ? chatScroll : listScroll
    drag={id:e.pointerId,x:e.clientX,y:e.clientY,scroller,top:scroller.scrollTop,progress:0}
  })
  watch.addEventListener('pointermove',e=>{
    if(!drag || drag.id!==e.pointerId)return
    const x=e.clientX-drag.x, y=e.clientY-drag.y
    if(!drag.axis) {
      if(Math.hypot(x,y)<6)return
      drag.axis=Math.abs(y)>Math.abs(x)?'y':'x'
      watch.setPointerCapture(e.pointerId)
      blockClick=true
    }
    if(drag.axis==='y' && !editor) {
      if(chat && y>6 && drag.top===0)drag.scroller.showTitle()
      drag.scroller.scrollTop=drag.top-y
    }
    if(drag.axis==='x' && (chat || editor)) {
      const p=drag.progress=Math.max(0,Math.min(1,x/watch.clientWidth))
      const layer=editor||chat
      layer.style.transform='translateX('+p*46+'%) scale('+(1-.42*p)+')'
      layer.style.opacity=1-p*.27
    }
  })
  function end(e) {
    if(e.type==='lostpointercapture' && e.target!==watch)return
    if(!drag || e.pointerId!==drag.id)return
    const p=drag.progress
    drag=null
    if(p>.31 && e.type==='pointerup')back()
    else if(p>0 && (editor||chat)){
      const layer=editor||chat
      slide(layer,{transform:layer.style.transform,opacity:layer.style.opacity},{transform:'none',opacity:1})
      layer.style.transform=layer.style.opacity=''
    }
  }
  for(const name of ['pointerup','pointercancel','lostpointercapture'])watch.addEventListener(name,end)
  watch.addEventListener('click',e=>{if(blockClick && e.detail){e.stopPropagation();e.preventDefault();blockClick=false}},true)
  function setup() {
    const composing=!!editor
    const top=listScroll?.scrollTop||0
    chat=editor=drag=null
    watch.replaceChildren()
    watch.setAttribute('aria-label',lang('Offline watch demo','Демо часов без сети'))
    list=el(watch,'div','pane')
    listScroll=el(list,'div','scroller')
    el(list,'div','cap','pixelGram')
    paintList()
    listScroll.scrollTop=top
    if(current!==null)open(current,false)
    if(composing)compose()
  }
  new MutationObserver(setup).observe(document.documentElement,{attributes:true,attributeFilter:['lang']})
  setup()
})()
