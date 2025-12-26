import React from 'react';
import { Button, Input, Space } from 'antd';
import { PlusOutlined, MinusCircleOutlined } from '@ant-design/icons';

interface KeyValueItem {
  key: string;
  value: string;
}

interface KeyValueEditorProps {
  value?: string; // JSON string
  onChange?: (value: string) => void;
}

/**
 * 键值对编辑器
 * 用于编辑技术参数等key-value形式的数据
 * 自动将键值对列表转换为JSON字符串
 */
const KeyValueEditor: React.FC<KeyValueEditorProps> = ({ value, onChange }) => {
  // 将JSON字符串解析为键值对数组
  const parseItems = (jsonStr?: string): KeyValueItem[] => {
    if (!jsonStr) return [{ key: '', value: '' }];
    try {
      const obj = JSON.parse(jsonStr);
      if (typeof obj === 'object' && obj !== null && !Array.isArray(obj)) {
        const items = Object.entries(obj).map(([k, v]) => ({
          key: k,
          value: String(v),
        }));
        return items.length > 0 ? items : [{ key: '', value: '' }];
      }
    } catch {
      // 解析失败，返回默认
    }
    return [{ key: '', value: '' }];
  };

  const items = parseItems(value);

  // 将键值对数组转换为JSON字符串
  const itemsToJson = (list: KeyValueItem[]): string => {
    const obj: Record<string, string> = {};
    list.forEach((item) => {
      if (item.key.trim()) {
        obj[item.key.trim()] = item.value;
      }
    });
    return Object.keys(obj).length > 0 ? JSON.stringify(obj, null, 2) : '';
  };

  const handleItemChange = (index: number, field: 'key' | 'value', newValue: string) => {
    const newItems = [...items];
    newItems[index] = { ...newItems[index], [field]: newValue };
    onChange?.(itemsToJson(newItems));
  };

  const handleAdd = () => {
    const newItems = [...items, { key: '', value: '' }];
    onChange?.(itemsToJson(newItems));
  };

  const handleRemove = (index: number) => {
    const newItems = items.filter((_, i) => i !== index);
    if (newItems.length === 0) {
      newItems.push({ key: '', value: '' });
    }
    onChange?.(itemsToJson(newItems));
  };

  return (
    <div>
      {items.map((item, index) => (
        <Space key={index} style={{ display: 'flex', marginBottom: 8 }} align="baseline">
          <Input
            placeholder="参数名称"
            value={item.key}
            onChange={(e) => handleItemChange(index, 'key', e.target.value)}
            style={{ width: 150 }}
          />
          <Input
            placeholder="参数值"
            value={item.value}
            onChange={(e) => handleItemChange(index, 'value', e.target.value)}
            style={{ width: 250 }}
          />
          {items.length > 1 && (
            <MinusCircleOutlined
              onClick={() => handleRemove(index)}
              style={{ color: '#ff4d4f', cursor: 'pointer' }}
            />
          )}
        </Space>
      ))}
      <Button type="dashed" onClick={handleAdd} block icon={<PlusOutlined />}>
        添加参数
      </Button>
    </div>
  );
};

export default KeyValueEditor;
