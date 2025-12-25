import request from '../utils/request';

export interface Message {
  id: number;
  memberId: number;
  title: string;
  content: string;
  type: string; // order, system, promotion
  isRead: number;
  createTime: string;
}

export interface MessageListResult {
  records: Message[];
  total: number;
  current: number;
}

/**
 * 获取消息列表
 */
export const getMessageList = (type?: string, pageNo: number = 1, pageSize: number = 20) => {
  return request.get<MessageListResult>('/h5/message/list', { params: { type, pageNo, pageSize } });
};

/**
 * 获取未读消息数量
 */
export const getUnreadCount = () => {
  return request.get<{ count: number }>('/h5/message/unread');
};

/**
 * 标记消息为已读
 */
export const markAsRead = (id: number) => {
  return request.post(`/h5/message/read/${id}`);
};

/**
 * 全部标记为已读
 */
export const markAllAsRead = () => {
  return request.post('/h5/message/readAll');
};

/**
 * 删除消息
 */
export const deleteMessage = (id: number) => {
  return request.delete(`/h5/message/${id}`);
};
