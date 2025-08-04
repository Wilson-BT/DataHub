<template>
  <div class="vab-editor-wrapper">
    <codemirror
      v-model="code"
      placeholder="请输入代码..."
      :extensions="extensions"
      :autofocus="true"
      :indent-with-tab="true"
      :tab-size="2"
      @update:model-value="handleValueUpdate"
      @ready="handleReady"
    />
  </div>
</template>

<script lang="ts" setup>
// Vue 3 组合式 API 导入
import { shallowRef, computed, ref, watch, nextTick } from 'vue'
// CodeMirror Vue 组件
import { Codemirror } from 'vue-codemirror'
// CodeMirror 核心功能
import { EditorView, keymap } from '@codemirror/view'
import { defaultKeymap } from '@codemirror/commands'
// SQL 语言支持
import { sql } from '@codemirror/lang-sql'
// 语法高亮相关
import { syntaxHighlighting, HighlightStyle } from '@codemirror/language'
import { tags } from '@lezer/highlight'

// 组件配置
defineOptions({
  name: 'SqlCodeEditor',  // 组件名称，用于调试和开发工具显示
})

// 组件属性定义
const props = defineProps({
  modelValue: {       // v-model 绑定的值
    type: String,     // 数据类型为字符串
    default: '',      // 默认为空字符串
  },
  readOnly: {       // 是否只读
    type: Boolean,
    default: false,
  },
})

// 组件事件定义
const emit = defineEmits(['update:modelValue'])  // 用于 v-model 双向绑定的事件

// 响应式数据
const code = ref(props.modelValue)  // 编辑器内容的本地副本

// 处理编辑器内容变化
const handleValueUpdate = (value: string) => {
  emit('update:modelValue', value)  // 向父组件发送更新事件，实现双向绑定
}

// 语法高亮配置 - 定义不同语法元素的颜色
const customHighlightStyle = HighlightStyle.define([
  // SQL 关键词（SELECT, FROM, WHERE 等）- 蓝色，正常字重
  { tag: tags.keyword, color: '#0000ff', fontWeight: 'normal' },
  // 注释（行注释 --、块注释 /* */）- 深绿色
  { tag: [tags.comment, tags.lineComment, tags.blockComment], color: '#008000'},
  // 字符串（用引号包围的文本）- 红色
  { tag: tags.string, color: '#a31515'},
  // 数字（整数、小数）- 绿色
  { tag: tags.number, color: '#098658'},
  // 操作符（+、-、=）、标点符号（,、;）、标识符、变量名 - 黑色
  { tag: [tags.operator, tags.punctuation, tags.name, tags.variableName], color: '#000000'},
])

// 主题配置 - 定义编辑器的外观样式
const customTheme = EditorView.theme({
  // 编辑器根容器的基础样式
  '&': {
    height: '100%',                    // 填满父容器高度
    fontFamily: 'Consolas, monospace', // 使用等宽字体
    fontSize: '15px',                  // 编辑区字体大小
    color: '#333',                     // 默认文字颜色（深灰色）
    backgroundColor: '#fff',           // 编辑器背景色（白色）
  },
  
  // 编辑器内容区域样式
  '.cm-content': {
    caretColor: '#000',               // 光标颜色（黑色）
    padding: '0 0 0 5px',            // 内容区左边距 5px，与行号栏保持距离
  },
  
  // 光标和文本选中样式
  '.cm-cursor': {
    borderLeft: '2px solid #000',     // 光标样式：2px 宽的黑色左边框
  },
  // 文本选中时的背景色（包括焦点状态和普通选中）
  '.cm-selectionBackground, &.cm-focused .cm-selectionBackground, .cm-content ::selection': {
    backgroundColor: '#b3d9ff !important', // 浅蓝色选中背景
  },
  
  // 行号栏样式配置
  '.cm-gutters': {
    backgroundColor: '#fff',          // 行号栏背景色（白色）
    color: '#2d8f5d',                // 行号文字颜色（深绿色）
    border: 'none',                  // 移除默认边框
    borderRight: '1px solid #e0e0e0', // 行号栏右侧边框（浅灰色分隔线）
    fontSize: '14px',                // 行号字体大小（比编辑区小 1px）
  },
  // 行号元素的具体样式
  '.cm-lineNumbers .cm-gutterElement': {
    padding: '0',                    // 移除默认内边距
    minWidth: '40px',               // 行号栏最小宽度（由35px改为40px）
    textAlign: 'center',            // 行号居中对齐
  },
  
  // 功能禁用配置
  '.cm-activeLine': { 
    backgroundColor: 'transparent'   // 移除当前行的背景高亮
  },
  // 隐藏代码折叠相关UI元素
  '.cm-foldGutter, .cm-foldPlaceholder': { 
    display: 'none !important'      // 完全隐藏折叠装订线和折叠占位符
  },
  // 禁用选中文本时相同内容的自动高亮
  '.cm-selectionMatch, .cm-searchMatch, .cm-searchMatch.cm-searchMatch-selected': {
    backgroundColor: 'transparent !important', // 设置为透明，不显示高亮
  },
})

// CodeMirror 扩展配置 - 定义编辑器的功能和外观
const extensions = computed(() => {
  const result = [
    sql(),                              // SQL 语言支持（语法解析、自动补全等）
    customTheme,                        // 自定义主题样式
    syntaxHighlighting(customHighlightStyle), // 语法高亮配置
    keymap.of([...defaultKeymap]),      // 键盘快捷键映射（复制、粘贴、撤销等）
  ]
  if (props.readOnly) {
    result.push(EditorView.editable.of(false))
  }
  return result
})

// 编辑器实例引用
const view = shallowRef()
const handleReady = (payload: any) => {
  view.value = payload.view           // 保存 CodeMirror 编辑器实例，用于后续操作
}

// 监听外部数据变化，实现双向绑定
watch(() => props.modelValue, (newValue) => {
  if (newValue !== code.value) {
    code.value = newValue             // 同步外部传入的值到编辑器
  }
}, { immediate: true })               // 立即执行一次，确保初始值正确

// 设置内容
const setValue = (val: string) => {
  code.value = val
}
// 获取内容
const getValue = () => code.value

// 获取选中的文本
const getSelectedText = () => {
  if (!view.value) return ''
  const state = view.value.state
  const selection = state.selection.main
  if (selection.empty) return ''
  return state.sliceDoc(selection.from, selection.to)
}


// 获取光标位置（行号/列号）
const getPosition = () => {
  if (!view.value) return null
  const state = view.value.state
  const pos = state.selection.main.head
  const line = state.doc.lineAt(pos)
  return { lineNumber: line.number, column: pos - line.from + 1 }
}

// 设置光标位置
const setPosition = (position: { lineNumber: number, column: number }) => {
  if (!view.value) return
  const line = view.value.state.doc.line(position.lineNumber)
  const offset = line.from + position.column - 1
  view.value.dispatch({
    selection: { anchor: offset }
  })
  view.value.focus()
}

// 获取/设置滚动
const getScrollTop = () => view.value?.scrollDOM.scrollTop ?? 0
const setScrollTop = (top: number) => {
  if (view.value) view.value.scrollDOM.scrollTop = top
}

// 强制刷新布局
const layout = () => nextTick(() => view.value?.requestMeasure())

// 编辑器聚焦方法
const focus = () => {
  view.value?.focus()
}

// 暴露方法
defineExpose({
  setValue,
  getValue,
  getPosition,
  setPosition,
  getScrollTop,
  setScrollTop,
  layout,
  focus,
  getSelectedText
})
</script>

<style lang="scss" scoped>
/* 编辑器容器的外层包装样式 */
.vab-editor-wrapper {
  display: flex;           /* 使用 Flexbox 布局 */
  width: 100%;            /* 占满父容器宽度 */
  height: 100%;           /* 占满父容器高度 */
  border: 1px solid #dcdfe6;  /* 编辑器外边框（Element Plus 风格的浅灰色） */
  border-radius: 4px;     /* 圆角边框 */
  overflow: hidden;       /* 隐藏超出容器的内容 */

  /* 编辑器主要元素的统一字体配置 */
  /* :deep() 用于穿透 scoped 样式，影响子组件内部元素 */
  :deep(.cm-editor),      /* CodeMirror 编辑器根元素 */
  :deep(.cm-content),     /* 内容区域 */
  :deep(.cm-line) {       /* 每一行代码 */
    font-family: Consolas, monospace !important;  /* 强制使用 Consolas 等宽字体 */
    font-size: 15px !important;                   /* 编辑区字体大小 15px */
  }

  /* 行号相关元素的字体配置（比编辑区小一号）*/
  :deep(.cm-gutters),     /* 行号栏容器 */
  :deep(.cm-lineNumbers) {  /* 行号数字元素 */
    font-family: Consolas, monospace !important;  /* 使用相同的等宽字体 */
    font-size: 14px !important;                   /* 行号字体大小 14px */
  }

  /* 编辑器布局配置 */
  :deep(.cm-editor) {
    flex-grow: 1;         /* 占据剩余的所有空间 */
    height: 100%;         /* 填满容器高度 */
    overflow-y: auto;     /* 将滚动控制移到这里，以提高布局稳定性 */
  }

  :deep(.cm-scroller) {
    /* 将滚动交由父级 .cm-editor 处理 */
    position: relative;    // 使伪元素定位基于自身
    
    /* 添加滚动条样式 */
    &::-webkit-scrollbar {
      width: 10px !important;  /* 垂直滚动条宽度 */
      height: 10px !important; /* 水平滚动条高度 */
    }
    
    &::-webkit-scrollbar-thumb {
      background-color: #c1c1c1 !important;
      border-radius: 0 !important;
      border: 1px solid #f1f1f1 !important;
      border-right-width: 0 !important;
      border-left-width: 0 !important;
    }
    
    &::-webkit-scrollbar-thumb:horizontal {
      border: 1px solid #f1f1f1 !important;
      border-top-width: 0 !important;
      border-bottom-width: 0 !important;
    }
    
    &::-webkit-scrollbar-track {
      background-color: #f1f1f1 !important;
      border-radius: 0 !important;
    }
    
    &::-webkit-scrollbar-thumb:hover {
      background-color: #a8a8a8 !important;
    }
  }

  /* 禁用文本匹配高亮功能的样式重写 */
  :deep(.cm-selectionMatch),                      /* 选中文本的匹配项 */
  :deep(.cm-searchMatch),                         /* 搜索匹配项 */
  :deep(.cm-searchMatch.cm-searchMatch-selected) { /* 当前选中的搜索匹配项 */
    background-color: transparent !important;     /* 强制设置为透明背景 */
  }

  :deep(.cm-editor *) {
    font-family: Consolas, monospace !important;
    white-space: pre !important;
    line-height: 1.5 !important;
  }
 
}
</style>
