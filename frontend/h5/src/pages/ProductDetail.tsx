import { useState, useEffect } from 'react';
import ProductDetailMobile from './ProductDetailMobile';
import ProductDetailPC from './ProductDetailPC';

const ProductDetail = () => {
    const [isMobile, setIsMobile] = useState(() => {
        const userAgent = navigator.userAgent || navigator.vendor || (window as any).opera;
        return /android/i.test(userAgent) || /iPad|iPhone|iPod/.test(userAgent) || window.innerWidth < 768;
    });

    useEffect(() => {
        const checkMobile = () => {
            const userAgent = navigator.userAgent || navigator.vendor || (window as any).opera;
            const mobile = /android/i.test(userAgent) || /iPad|iPhone|iPod/.test(userAgent) || window.innerWidth < 768;
            setIsMobile(mobile);
        };
        window.addEventListener('resize', checkMobile);
        return () => window.removeEventListener('resize', checkMobile);
    }, []);

    return isMobile ? <ProductDetailMobile /> : <ProductDetailPC />;
};

export default ProductDetail;
