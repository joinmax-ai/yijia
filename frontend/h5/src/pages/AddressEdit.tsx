import { useEffect, useState } from 'react';
import AddressEditMobile from './AddressEditMobile';
import AddressEditPC from './AddressEditPC';

const AddressEdit = () => {
  const [isMobile, setIsMobile] = useState<boolean | null>(null);

  useEffect(() => {
    const checkMobile = () => {
      const userAgent = navigator.userAgent || navigator.vendor || (window as any).opera;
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

  // 等待设备类型判断完成后再渲染，避免组件挂载两次
  if (isMobile === null) {
    return null;
  }

  return isMobile ? <AddressEditMobile /> : <AddressEditPC />;
};

export default AddressEdit;
