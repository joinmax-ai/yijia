import { useState, useEffect } from 'react';
import FavoriteListMobile from './FavoriteListMobile';
import FavoriteListPC from './FavoriteListPC';

const FavoriteList = () => {
  const [isMobile, setIsMobile] = useState(false);

  useEffect(() => {
    const checkMobile = () => {
      const userAgent = navigator.userAgent || navigator.vendor || (window as unknown as { opera: string }).opera;
      if (/android/i.test(userAgent) || /iPad|iPhone|iPod/.test(userAgent)) {
        setIsMobile(true);
      } else {
        setIsMobile(window.innerWidth < 768);
      }
    };
    checkMobile();
    window.addEventListener('resize', checkMobile);
    return () => window.removeEventListener('resize', checkMobile);
  }, []);

  return isMobile ? <FavoriteListMobile /> : <FavoriteListPC />;
};

export default FavoriteList;
