import React, { useState } from 'react';
import { Upload, Modal, message } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import type { UploadFile, UploadProps, RcFile } from 'antd/es/upload/interface';

interface MultiImageUploadProps {
  value?: string[];
  onChange?: (value: string[]) => void;
  maxCount?: number;
}

const getBase64 = (file: RcFile): Promise<string> =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.readAsDataURL(file);
    reader.onload = () => resolve(reader.result as string);
    reader.onerror = (error) => reject(error);
  });

/**
 * 多图上传组件
 * 用于商品相册等需要上传多张图片的场景
 */
const MultiImageUpload: React.FC<MultiImageUploadProps> = ({ value = [], onChange, maxCount = 10 }) => {
  const [previewOpen, setPreviewOpen] = useState(false);
  const [previewImage, setPreviewImage] = useState('');
  const [previewTitle, setPreviewTitle] = useState('');
  
  // 直接从 value 计算 fileList，避免 useEffect 同步问题
  const fileList: UploadFile[] = value.map((url, index) => ({
    uid: `-${index}-${url}`,
    name: url.substring(url.lastIndexOf('/') + 1) || `image-${index}`,
    status: 'done',
    url: url,
  }));

  const handleCancel = () => setPreviewOpen(false);

  const handlePreview = async (file: UploadFile) => {
    if (!file.url && !file.preview) {
      file.preview = await getBase64(file.originFileObj as RcFile);
    }
    setPreviewImage(file.url || (file.preview as string));
    setPreviewOpen(true);
    setPreviewTitle(file.name || file.url!.substring(file.url!.lastIndexOf('/') + 1));
  };

  const handleChange: UploadProps['onChange'] = ({ fileList: newFileList }) => {
    // 提取所有已完成上传的URL
    const urls: string[] = [];
    
    newFileList.forEach(file => {
      if (file.status === 'done') {
        // 新上传的文件
        if (file.response && file.response.success) {
          const url = file.response.result?.url || file.response.result;
          if (url) urls.push(url);
        } 
        // 已存在的文件
        else if (file.url) {
          urls.push(file.url);
        }
      }
    });
    
    onChange?.(urls);
  };

  const handleRemove = (file: UploadFile) => {
    const newUrls = value.filter(url => url !== file.url);
    onChange?.(newUrls);
    return false; // 阻止默认的删除行为，由我们手动控制
  };

  const beforeUpload = (file: RcFile) => {
    const isImage = file.type.startsWith('image/');
    if (!isImage) {
      message.error('只能上传图片文件!');
      return Upload.LIST_IGNORE;
    }
    const isLt5M = file.size / 1024 / 1024 < 5;
    if (!isLt5M) {
      message.error('图片大小不能超过 5MB!');
      return Upload.LIST_IGNORE;
    }
    return true;
  };

  const uploadButton = (
    <div>
      <PlusOutlined />
      <div style={{ marginTop: 8 }}>上传图片</div>
    </div>
  );

  return (
    <>
      <Upload
        action="/admin/common/upload"
        headers={{ Authorization: `Bearer ${localStorage.getItem('token') || ''}` }}
        listType="picture-card"
        fileList={fileList}
        onPreview={handlePreview}
        onChange={handleChange}
        onRemove={handleRemove}
        beforeUpload={beforeUpload}
        maxCount={maxCount}
        multiple
      >
        {fileList.length >= maxCount ? null : uploadButton}
      </Upload>
      <Modal open={previewOpen} title={previewTitle} footer={null} onCancel={handleCancel}>
        <img alt="preview" style={{ width: '100%' }} src={previewImage} />
      </Modal>
    </>
  );
};

export default MultiImageUpload;
