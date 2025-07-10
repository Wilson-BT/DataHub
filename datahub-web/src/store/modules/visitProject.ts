import { defineStore } from 'pinia'

interface VisitProjectState {
  visitedProjects: any[]
  currentProject: any
}

export const useVisitProjectStore = defineStore('visitProject', {
  state: (): VisitProjectState => ({
    visitedProjects: [],
    currentProject: null,
  }),

  getters: {
    getVisitedProjects: (state) => state.visitedProjects,
    getCurrentProject: (state) => state.currentProject,
  },

  actions: {
    // 添加访问过的项目
    addVisitedProject(project: any) {
      const exists = this.visitedProjects.find((p) => p.id === project.id)
      if (!exists) {
        this.visitedProjects.unshift(project)
        // 只保留最近访问的10个项目
        if (this.visitedProjects.length > 10) {
          this.visitedProjects = this.visitedProjects.slice(0, 10)
        }
      }
    },

    // 设置当前项目
    setCurrentProject(project: any) {
      this.currentProject = project
      if (project) {
        this.addVisitedProject(project)
      }
    },

    // 清除访问记录
    clearVisitedProjects() {
      this.visitedProjects = []
      this.currentProject = null
    },

    // 移除特定项目
    removeVisitedProject(projectId: number) {
      this.visitedProjects = this.visitedProjects.filter((p) => p.id !== projectId)
      if (this.currentProject?.id === projectId) {
        this.currentProject = null
      }
    },
  },
}) 