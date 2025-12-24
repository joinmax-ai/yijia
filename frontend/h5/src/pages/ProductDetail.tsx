import { useState, useEffect } from 'react';
import ProductDetailMobile from './ProductDetailMobile';
import ProductDetailPC from './ProductDetailPC';

const ProductDetail = () => {
    const [isMobile, setIsMobile] = useState(false);

    useEffect(() => {
        const checkMobile = () => {
            const userAgent = navigator.userAgent || navigator.vendor || (window as any).opera;
            if (/android/i.test(userAgent) || /iPad|iPhone|iPod/.test(userAgent) || window.innerWidth < 768) {
                setIsMobile(true);
            } else {
                setIsMobile(false);
            }
        };
        checkMobile();
        window.addEventListener('resize', checkMobile);
        return () => window.removeEventListener('resize', checkMobile);
    }, []);

    return isMobile ? <ProductDetailMobile /> : <ProductDetailPC />;
};

export default ProductDetail;
