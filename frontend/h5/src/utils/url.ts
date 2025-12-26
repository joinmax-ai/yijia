/**
 * 将绝对URL转为相对路径，以便通过vite代理
 * 解决后端返回 http://localhost:8080/upload/... 格式URL在前端无法加载的问题
 */
export const fixImageUrl = (url: string | undefined | null): string => {
  if (!url) return 'https://via.placeholder.com/200?text=No+Image';
  // 移除 http://localhost:8080 前缀
  if (url.startsWith('http://localhost:8080')) {
    return url.replace('http://localhost:8080', '');
  }
  return url;
};
