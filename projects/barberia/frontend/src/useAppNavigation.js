import { useLocation, useNavigate } from 'react-router-dom';

function useAppNavigation() {
    const navigate = useNavigate();
    const { pathname } = useLocation();
    const prefix = pathname.startsWith('/demo/') ? '/demo' : '';

    return (path) => {
        const destination = path === '/' && prefix ? '/demo/barbers' : `${prefix}${path}`;
        navigate(destination);
    };
}

export default useAppNavigation;
