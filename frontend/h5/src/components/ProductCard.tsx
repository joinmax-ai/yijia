import { Image } from 'antd-mobile';
import { useNavigate } from 'react-router-dom';

interface Product {
  id: number | string;
  sku?: string;
  name: string;
  price: number;
  image: string;
}

interface ProductCardProps {
  product: Product;
}

const ProductCard = ({ product }: ProductCardProps) => {
  const navigate = useNavigate();

  return (
    <div 
      className="glass-card" 
      onClick={() => navigate(`/product/${product.id}`)}
      style={{ overflow: 'hidden', padding: 0 }}
    >
      <Image 
        src={product.image} 
        height={160} 
        fit='cover' 
        style={{ display: 'block' }}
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
          <span style={{ 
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
