import { useState, useEffect } from 'react';
import HomePC from './HomePC';
import HomeMobile from './HomeMobile';

const getIsMobile = () => {
    const userAgent = navigator.userAgent || navigator.vendor || (window as unknown as { opera: string }).opera;
    
    // 检测移动设备 User-Agent
    const isMobileUA = /android|iPad|iPhone|iPod|webOS|BlackBerry|IEMobile|Opera Mini/i.test(userAgent);
    
    // iOS 13+ Safari 默认请求桌面版网站，需要通过触摸事件检测
    const hasTouch = 'ontouchstart' in window || navigator.maxTouchPoints > 0;
    const isSmallScreen = window.innerWidth < 768;
    const isMacDesktop = /Macintosh/i.test(userAgent) && !hasTouch;
    
    if (isMobileUA) return true;
    if (hasTouch && isSmallScreen && !isMacDesktop) return true;
    return isSmallScreen;
};

const Home = () => {
    const [isMobile, setIsMobile] = useState(getIsMobile());

    useEffect(() => {
        const checkMobile = () => {
            setIsMobile(getIsMobile());
        };
        window.addEventListener('resize', checkMobile);
        return () => window.removeEventListener('resize', checkMobile);
    }, []);

    return isMobile ? <HomeMobile /> : <HomePC />;
};

export default Home;
