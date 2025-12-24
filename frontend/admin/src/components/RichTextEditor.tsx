import React from 'react';
import { Input } from 'antd';

interface RichTextEditorProps {
  value?: string;
  onChange?: (value: string) => void;
}

const RichTextEditor: React.FC<RichTextEditorProps> = ({ value, onChange }) => {
  return (
    <Input.TextArea 
      value={value} 
      onChange={(e) => onChange?.(e.target.value)} 
      rows={10} 
      placeholder="请输入商品描述 (富文本编辑器组件安装失败，暂使用普通文本域)"
    />
  );
};

export default RichTextEditor;
