import { Employee } from './employee';

describe('Employee', () => {
  it('should create an instance', () => {
    expect(new Employee(1,'dummy', 'dummylast','dummyemail')).toBeTruthy();
  });
});
