import { nanoid } from 'nanoid';

/**
 * 会话管理器
 * 管理用户、数据源、tab 的会话绑定关系
 */
export class SessionManager {
  private sessionId: string;
  private userId: string;
  private dataSourceId: string;
  private tabId: string;
  private createdAt: Date;

  constructor(userId: string, dataSourceId: string, tabId: string) {
    this.sessionId = nanoid();
    this.userId = userId;
    this.dataSourceId = dataSourceId;
    this.tabId = tabId;
    this.createdAt = new Date();
    console.log(`会话ID已生成: ${this.sessionId}, 用户: ${userId}, 数据源: ${dataSourceId}, Tab: ${tabId}`);
  }

  /**
   * 获取会话ID
   */
  public getSessionId(): string {
    return this.sessionId;
  }

  /**
   * 获取用户ID
   */
  public getUserId(): string {
    return this.userId;
  }

  /**
   * 获取数据源ID
   */
  public getDataSourceId(): string {
    return this.dataSourceId;
  }

  /**
   * 获取Tab ID
   */
  public getTabId(): string {
    return this.tabId;
  }

  /**
   * 获取创建时间
   */
  public getCreatedAt(): Date {
    return this.createdAt;
  }

  /**
   * 重新生成会话ID（用于会话过期后重新创建）
   */
  public regenerateSessionId(): string {
    this.sessionId = nanoid();
    this.createdAt = new Date();
    console.log(`会话ID已重新生成: ${this.sessionId}, 用户: ${this.userId}, 数据源: ${this.dataSourceId}, Tab: ${this.tabId}`);
    return this.sessionId;
  }

  /**
   * 检查会话是否匹配指定的用户、数据源、tab
   */
  public matches(userId: string, dataSourceId: string, tabId: string): boolean {
    return this.userId === userId && this.dataSourceId === dataSourceId && this.tabId === tabId;
  }

  /**
   * 获取会话的唯一标识符（用于内部索引）
   */
  public getUniqueKey(): string {
    return `${this.userId}-${this.dataSourceId}-${this.tabId}`;
  }
}

/**
 * 会话管理器
 * 用于创建和管理多个会话实例
 */
const sessions = new Map<string, SessionManager>();
const sessionsByUniqueKey = new Map<string, SessionManager>();

/**
 * 创建会话管理器
 */
export function createSession(userId: string, dataSourceId: string, tabId: string): SessionManager {
  const uniqueKey = `${userId}-${dataSourceId}-${tabId}`;
  
  // 如果已存在相同的用户-数据源-tab组合，先移除旧的会话
  const existingSession = sessionsByUniqueKey.get(uniqueKey);
  if (existingSession) {
    removeSession(existingSession.getSessionId());
  }

  const sessionManager = new SessionManager(userId, dataSourceId, tabId);
  sessions.set(sessionManager.getSessionId(), sessionManager);
  sessionsByUniqueKey.set(uniqueKey, sessionManager);
  return sessionManager;
}

/**
 * 根据用户ID、数据源ID、TabID获取会话管理器
 */
export function getSessionByKey(userId: string, dataSourceId: string, tabId: string): SessionManager | undefined {
  const uniqueKey = `${userId}-${dataSourceId}-${tabId}`;
  return sessionsByUniqueKey.get(uniqueKey);
}

/**
 * 根据数据源ID获取会话管理器（兼容旧接口）
 */
export function getSessionByDataSource(dataSourceId: string): SessionManager | undefined {
  for (const session of sessions.values()) {
    if (session.getDataSourceId() === dataSourceId) {
      return session;
    }
  }
  return undefined;
}

/**
 * 获取会话管理器
 */
export function getSession(sessionId: string): SessionManager | undefined {
  return sessions.get(sessionId);
}

/**
 * 移除会话管理器
 */
export function removeSession(sessionId: string): void {
  const session = sessions.get(sessionId);
  if (session) {
    sessions.delete(sessionId);
    sessionsByUniqueKey.delete(session.getUniqueKey());
  }
}

/**
 * 根据用户ID移除所有会话
 */
export function removeSessionsByUser(userId: string): void {
  const sessionsToRemove: string[] = [];
  for (const session of sessions.values()) {
    if (session.getUserId() === userId) {
      sessionsToRemove.push(session.getSessionId());
    }
  }
  sessionsToRemove.forEach(sessionId => removeSession(sessionId));
}

/**
 * 获取用户的所有会话
 */
export function getSessionsByUser(userId: string): SessionManager[] {
  const userSessions: SessionManager[] = [];
  for (const session of sessions.values()) {
    if (session.getUserId() === userId) {
      userSessions.push(session);
    }
  }
  return userSessions;
}

/**
 * 清理所有会话
 */
export function cleanupAllSessions(): void {
  sessions.clear();
  sessionsByUniqueKey.clear();
}