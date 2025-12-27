import React from 'react';
import './Skeleton.css';

interface SkeletonProps {
  /** 骨架屏类型 */
  type?: 'text' | 'avatar' | 'image' | 'card' | 'list' | 'product';
  /** 自定义宽度 */
  width?: string | number;
  /** 自定义高度 */
  height?: string | number;
  /** 行数（用于文本类型） */
  rows?: number;
  /** 是否显示动画 */
  animated?: boolean;
  /** 是否圆角 */
  round?: boolean;
  /** 自定义类名 */
  className?: string;
}

/**
 * 骨架屏组件
 * 用于页面加载时展示占位内容，提升用户感知速度
 */
const Skeleton: React.FC<SkeletonProps> = ({
  type = 'text',
  width,
  height,
  rows = 3,
  animated = true,
  round = false,
  className = '',
}) => {
  const baseClass = `skeleton ${animated ? 'skeleton-animated' : ''} ${round ? 'skeleton-round' : ''} ${className}`;

  const style: React.CSSProperties = {
    width: typeof width === 'number' ? `${width}px` : width,
    height: typeof height === 'number' ? `${height}px` : height,
  };

  // 文本骨架屏
  if (type === 'text') {
    return (
      <div className="skeleton-text">
        {Array.from({ length: rows }).map((_, index) => (
          <div
            key={index}
            className={`${baseClass} skeleton-text-row`}
            style={{
              ...style,
              width: index === rows - 1 ? '60%' : '100%',
            }}
          />
        ))}
      </div>
    );
  }

  // 头像骨架屏
  if (type === 'avatar') {
    return (
      <div
        className={`${baseClass} skeleton-avatar`}
        style={{ ...style, width: width || 48, height: height || 48 }}
      />
    );
  }

  // 图片骨架屏
  if (type === 'image') {
    return (
      <div
        className={`${baseClass} skeleton-image`}
        style={{ ...style, width: width || '100%', height: height || 200 }}
      />
    );
  }

  // 卡片骨架屏
  if (type === 'card') {
    return (
      <div className="skeleton-card">
        <div className={`${baseClass} skeleton-card-image`} />
        <div className="skeleton-card-content">
          <div className={`${baseClass} skeleton-card-title`} />
          <div className={`${baseClass} skeleton-card-desc`} />
          <div className={`${baseClass} skeleton-card-price`} />
        </div>
      </div>
    );
  }

  // 列表项骨架屏
  if (type === 'list') {
    return (
      <div className="skeleton-list-item">
        <div className={`${baseClass} skeleton-list-avatar`} />
        <div className="skeleton-list-content">
          <div className={`${baseClass} skeleton-list-title`} />
          <div className={`${baseClass} skeleton-list-desc`} />
        </div>
      </div>
    );
  }

  // 商品卡片骨架屏
  if (type === 'product') {
    return (
      <div className="skeleton-product">
        <div className={`${baseClass} skeleton-product-image`} />
        <div className="skeleton-product-info">
          <div className={`${baseClass} skeleton-product-title`} />
          <div className={`${baseClass} skeleton-product-subtitle`} />
          <div className="skeleton-product-bottom">
            <div className={`${baseClass} skeleton-product-price`} />
            <div className={`${baseClass} skeleton-product-btn`} />
          </div>
        </div>
      </div>
    );
  }

  // 默认矩形骨架屏
  return <div className={baseClass} style={style} />;
};

// ============== 预设骨架屏组件 ==============

/** 商品列表骨架屏 */
export const ProductListSkeleton: React.FC<{ count?: number }> = ({ count = 4 }) => (
  <div className="skeleton-product-list">
    {Array.from({ length: count }).map((_, index) => (
      <Skeleton key={index} type="product" />
    ))}
  </div>
);

/** 首页骨架屏 */
export const HomeSkeleton: React.FC = () => (
  <div className="skeleton-home">
    {/* 轮播图 */}
    <Skeleton type="image" height={180} />
    {/* 分类导航 */}
    <div className="skeleton-home-nav">
      {Array.from({ length: 5 }).map((_, i) => (
        <div key={i} className="skeleton-home-nav-item">
          <Skeleton type="avatar" width={44} height={44} />
          <Skeleton width={40} height={12} />
        </div>
      ))}
    </div>
    {/* 商品区块 */}
    <div className="skeleton-home-section">
      <Skeleton width={100} height={20} />
      <ProductListSkeleton count={4} />
    </div>
  </div>
);

/** 商品详情骨架屏 */
export const ProductDetailSkeleton: React.FC = () => (
  <div className="skeleton-product-detail">
    <Skeleton type="image" height={300} />
    <div className="skeleton-product-detail-info">
      <Skeleton width="80%" height={24} />
      <Skeleton width={120} height={32} />
      <Skeleton type="text" rows={3} />
    </div>
  </div>
);

/** 订单列表骨架屏 */
export const OrderListSkeleton: React.FC<{ count?: number }> = ({ count = 3 }) => (
  <div className="skeleton-order-list">
    {Array.from({ length: count }).map((_, index) => (
      <div key={index} className="skeleton-order-item">
        <div className="skeleton-order-header">
          <Skeleton width={100} height={16} />
          <Skeleton width={60} height={16} />
        </div>
        <Skeleton type="list" />
        <div className="skeleton-order-footer">
          <Skeleton width={80} height={14} />
          <Skeleton width={100} height={32} round />
        </div>
      </div>
    ))}
  </div>
);

export default Skeleton;
