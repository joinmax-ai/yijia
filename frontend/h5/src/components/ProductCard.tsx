import { Image } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';
import { fixImageUrl } from '../utils/url';

interface Product {
  id: number | string;
  sku?: string;
  name: string;
  price: number;
  image?: string;
  mainImage?: string;
}

interface ProductCardProps {
  product: Product;
}

const ProductCard = ({ product }: ProductCardProps) => {
  const navigate = useNavigate();
  // 兼容 image 和 mainImage 两种字段名，并修复URL
  const imageUrl = fixImageUrl(product.image || product.mainImage);

  return (
    <div 
      className="glass-card" 
      onClick={() => navigate(`/product/${product.id}`)}
      style={{ overflow: 'hidden', padding: 0 }}
    >
      <Image 
        src={imageUrl} 
        height={160} 
        fit='cover' 
        style={{ display: 'block' }}
        fallback={<div style={{ height: 160, background: '#f5f5f5', display: 'flex', alignItems: 'center', justifyContent: 'center', color: '#ccc' }}>暂无图片</div>}
      />
      <div style={{ padding: 12 }}>
        <div style={{ 
          fontSize: 14, 
          fontWeight: 600, 
          color: 'var(--text-color)',
          marginBottom: 8,
          overflow: 'hidden',
          textOverflow: 'ellipsis',
          whiteSpace: 'nowrap'
        }}>
          {product.name}
        </div>
        <div style={{ 
          display: 'flex', 
          justifyContent: 'space-between', 
          alignItems: 'center' 
        }}>
          <span style={{ 
            color: '#ff4d4f', 
            fontSize: 16, 
            fontWeight: 'bold' 
          }}>
            ¥{Number(product.price || 0).toFixed(2)}
          </span>
          <span 
            onClick={(e) => {
              e.stopPropagation();
              navigate(`/product/list?type=similar&id=${product.id}`);
            }}
            style={{ 
            fontSize: 10, 
            color: '#999', 
            background: '#f5f5f5', 
            padding: '2px 6px', 
            borderRadius: 4 
          }}>
            看相似
          </span>
        </div>
      </div>
    </div>
  );
};

export default ProductCard;
