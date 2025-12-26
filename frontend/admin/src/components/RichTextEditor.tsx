import React from 'react';
import { Input } from 'antd';

interface RichTextEditorProps {
  value?: string;
  onChange?: (value: string) => void;
}

/**
 * 临时使用 TextArea 代替 WangEditor
 * 原因: WangEditor 与 React 19 存在兼容性问题导致页面空白
 * TODO: 待 WangEditor 更新后切换回真正的富文本编辑器
 */
const RichTextEditor: React.FC<RichTextEditorProps> = ({ value, onChange }) => {
  return (
    <Input.TextArea
      value={value}
      onChange={(e) => onChange?.(e.target.value)}
      rows={10}
      placeholder="请输入商品详情内容（支持HTML）"
      style={{ fontFamily: 'monospace' }}
    />
  );
};

export default RichTextEditor;
