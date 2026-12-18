import { Component } from 'react';

class ErrorBoundary extends Component {
  constructor(props) {
    super(props);
    this.state = { hasError: false };
  }

  static getDerivedStateFromError() {
    return { hasError: true };
  }

  componentDidCatch(error, info) {
    console.error(error, info.componentStack);
  }

  render() {
    if (this.state.hasError) {
      return (
        <div className="error-fallback" role="alert">
          <h1>화면을 보여 드리지 못했어요</h1>
          <p>잠시 후 다시 시도해 주세요. 문제가 계속되면 처음 화면으로 돌아가 주세요.</p>
          <button type="button" className="btn btn-primary" onClick={() => window.location.assign('/')}>
            처음 화면으로
          </button>
        </div>
      );
    }
    return this.props.children;
  }
}

export default ErrorBoundary;
