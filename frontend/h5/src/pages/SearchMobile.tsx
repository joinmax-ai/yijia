import { useState, useCallback, useRef, useEffect } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';
import { NavBar, SearchBar, List, Image, InfiniteScroll, Empty, Tag, Space } from 'antd-mobile';
import { CloseCircleOutline, FireFill, SearchOutline, ClockCircleOutline } from 'antd-mobile-icons';
import { searchProducts, getHotKeywords, recordSearch } from '../api/search';
import type { ProductItem } from '../api/search';

const SEARCH_HISTORY_KEY = 'h5_search_history';
const MAX_HISTORY_COUNT = 10;

// 本地存储搜索历史
const getSearchHistory = (): string[] => {
    try {
        const history = localStorage.getItem(SEARCH_HISTORY_KEY);
        return history ? JSON.parse(history) : [];
    } catch {
        return [];
    }
};

const saveSearchHistory = (keyword: string) => {
    try {
        let history = getSearchHistory();
        // 移除已存在的相同关键词
        history = history.filter(k => k !== keyword);
        // 添加到开头
        history.unshift(keyword);
        // 保留最多10条
        history = history.slice(0, MAX_HISTORY_COUNT);
        localStorage.setItem(SEARCH_HISTORY_KEY, JSON.stringify(history));
    } catch {
        // ignore
    }
};

const clearSearchHistory = () => {
    localStorage.removeItem(SEARCH_HISTORY_KEY);
};

const SearchMobile = () => {
    const navigate = useNavigate();
    const [urlParams] = useSearchParams();
    const initialKeyword = urlParams.get('q') || '';

    const [products, setProducts] = useState<ProductItem[]>([]);
    const [hasMore, setHasMore] = useState(false);
    const pageNoRef = useRef(1);
    const [searchValue, setSearchValue] = useState(initialKeyword);
    const currentKeywordRef = useRef(initialKeyword);
    const [isSearching, setIsSearching] = useState(!!initialKeyword);

    // 热搜词
    const [hotKeywords, setHotKeywords] = useState<string[]>([]);
    // 搜索历史
    const [searchHistory, setSearchHistory] = useState<string[]>([]);

    // 加载热搜词和搜索历史
    useEffect(() => {
        const fetchHotKeywords = async () => {
            try {
                const res = await getHotKeywords(10) as unknown as { keywords: string[] };
                if (res?.keywords) {
                    setHotKeywords(res.keywords);
                }
            } catch {
                // 默认热搜词
                setHotKeywords(['华为手机', '苹果', '小米', '笔记本电脑', '耳机', '空调', '冰箱', '洗衣机']);
            }
        };
        fetchHotKeywords();
        setSearchHistory(getSearchHistory());
    }, []);

    // 如果有初始关键词，触发搜索
    useEffect(() => {
        if (initialKeyword) {
            setIsSearching(true);
            setHasMore(true);
        }
    }, [initialKeyword]);

    const loadMore = useCallback(async () => {
        if (!currentKeywordRef.current) {
            setHasMore(false);
            return;
        }

        try {
            const res = await searchProducts({
                keyword: currentKeywordRef.current,
                pageNo: pageNoRef.current,
                pageSize: 20
            });
            const data = res as unknown as { records: ProductItem[]; total: number };

            if (data.records && data.records.length > 0) {
                setProducts(prev => {
                    const newProducts = pageNoRef.current === 1 ? data.records : [...prev, ...data.records];
                    setHasMore(newProducts.length < data.total);
                    return newProducts;
                });
                pageNoRef.current += 1;

                // 记录搜索（只在第一页记录）
                if (pageNoRef.current === 2) {
                    recordSearch(currentKeywordRef.current, data.total).catch(() => {});
                }
            } else {
                setHasMore(false);
            }
        } catch {
            setHasMore(false);
        }
    }, []);

    const handleSearch = useCallback((val: string) => {
        const trimmedVal = val.trim();
        if (!trimmedVal) return;

        // 保存搜索历史
        saveSearchHistory(trimmedVal);
        setSearchHistory(getSearchHistory());

        setSearchValue(trimmedVal);
        currentKeywordRef.current = trimmedVal;
        pageNoRef.current = 1;
        setProducts([]);
        setHasMore(true);
        setIsSearching(true);
        navigate(`/search?q=${encodeURIComponent(trimmedVal)}`, { replace: true });
    }, [navigate]);

    const handleClearHistory = () => {
        clearSearchHistory();
        setSearchHistory([]);
    };

    const handleClickKeyword = (keyword: string) => {
        handleSearch(keyword);
    };

    const handleCancelSearch = () => {
        setIsSearching(false);
        setProducts([]);
        setSearchValue('');
        currentKeywordRef.current = '';
        navigate('/search', { replace: true });
    };

    return (
        <div style={{ minHeight: '100vh', background: '#f5f5f5' }}>
            <NavBar onBack={() => navigate(-1)} right={
                isSearching && <span onClick={handleCancelSearch} style={{ color: 'var(--primary-color)' }}>取消</span>
            }>
                搜索
            </NavBar>

            <div style={{ padding: '12px', background: '#fff' }}>
                <SearchBar
                    placeholder="搜索商品"
                    value={searchValue}
                    onChange={setSearchValue}
                    onSearch={handleSearch}
                    style={{ '--background': '#f5f5f5' } as React.CSSProperties}
                />
            </div>

            {!isSearching ? (
                <div style={{ padding: '16px' }}>
                    {/* 热门搜索 */}
                    <div style={{ marginBottom: 24 }}>
                        <div style={{ display: 'flex', alignItems: 'center', marginBottom: 12 }}>
                            <FireFill color="#ff4d4f" style={{ marginRight: 6 }} />
                            <span style={{ fontWeight: 'bold', fontSize: 15 }}>热门搜索</span>
                        </div>
                        <Space wrap>
                            {hotKeywords.map((keyword, index) => (
                                <Tag
                                    key={keyword}
                                    color={index < 3 ? '#fff1f0' : 'default'}
                                    style={{
                                        padding: '6px 12px',
                                        borderRadius: 16,
                                        cursor: 'pointer',
                                        color: index < 3 ? '#ff4d4f' : '#666',
                                        border: index < 3 ? '1px solid #ffccc7' : '1px solid #eee'
                                    }}
                                    onClick={() => handleClickKeyword(keyword)}
                                >
                                    {index < 3 && <SearchOutline style={{ marginRight: 4 }} />}
                                    {keyword}
                                </Tag>
                            ))}
                        </Space>
                    </div>

                    {/* 搜索历史 */}
                    {searchHistory.length > 0 && (
                        <div>
                            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: 12 }}>
                                <div style={{ display: 'flex', alignItems: 'center' }}>
                                    <ClockCircleOutline color="#999" style={{ marginRight: 6 }} />
                                    <span style={{ fontWeight: 'bold', fontSize: 15 }}>搜索历史</span>
                                </div>
                                <CloseCircleOutline
                                    color="#999"
                                    style={{ cursor: 'pointer' }}
                                    onClick={handleClearHistory}
                                />
                            </div>
                            <Space wrap>
                                {searchHistory.map(keyword => (
                                    <Tag
                                        key={keyword}
                                        style={{
                                            padding: '6px 12px',
                                            borderRadius: 16,
                                            cursor: 'pointer',
                                            background: '#f5f5f5',
                                            color: '#666'
                                        }}
                                        onClick={() => handleClickKeyword(keyword)}
                                    >
                                        {keyword}
                                    </Tag>
                                ))}
                            </Space>
                        </div>
                    )}
                </div>
            ) : (
                <>
                    {products.length === 0 && !hasMore ? (
                        <Empty description="暂无相关商品" style={{ marginTop: 100 }} />
                    ) : (
                        <List>
                            {products.map(product => (
                                <List.Item
                                    key={product.sku}
                                    prefix={
                                        <Image
                                            src={product.mainImage || 'https://via.placeholder.com/80'}
                                            width={80}
                                            height={80}
                                            fit="cover"
                                            style={{ borderRadius: 4 }}
                                        />
                                    }
                                    description={
                                        <div>
                                            <span style={{ color: '#ff4400', fontWeight: 'bold' }}>¥{product.price}</span>
                                            {product.marketPrice > product.price && (
                                                <span style={{ textDecoration: 'line-through', color: '#999', marginLeft: 8, fontSize: 12 }}>
                                                    ¥{product.marketPrice}
                                                </span>
                                            )}
                                        </div>
                                    }
                                    onClick={() => navigate(`/product/${product.sku}`)}
                                >
                                    {product.name}
                                </List.Item>
                            ))}
                        </List>
                    )}

                    <InfiniteScroll loadMore={loadMore} hasMore={hasMore} />
                </>
            )}
        </div>
    );
};

export default SearchMobile;
