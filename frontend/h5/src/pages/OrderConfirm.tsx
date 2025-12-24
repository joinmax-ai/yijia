import { useState, useEffect } from 'react';
import OrderConfirmMobile from './OrderConfirmMobile';
import OrderConfirmPC from './OrderConfirmPC';

const OrderConfirm = () => {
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

    return isMobile ? <OrderConfirmMobile /> : <OrderConfirmPC />;
};

export default OrderConfirm;
