import { useId, useState } from "react";

type PasswordFieldProps = {
  value: string;
  onChange: (value: string) => void;
  placeholder?: string;
  required?: boolean;
  autoComplete?: string;
  className?: string;
  label?: string;
};

export function PasswordField({
  value,
  onChange,
  placeholder,
  required,
  autoComplete,
  className = "mt-1",
  label = "Password",
}: PasswordFieldProps) {
  const id = useId();
  const [show, setShow] = useState(false);

  return (
    <div className={className}>
      <input
        type={show ? "text" : "password"}
        aria-label={label}
        className="w-full rounded-xl border border-slate-200 px-3 py-2"
        value={value}
        placeholder={placeholder}
        required={required}
        autoComplete={autoComplete}
        onChange={(e) => onChange(e.target.value)}
      />
      <label htmlFor={id} className="mt-2 flex items-center gap-2 text-sm font-normal text-slate-600">
        <input id={id} type="checkbox" checked={show} onChange={(e) => setShow(e.target.checked)} />
        Show password
      </label>
    </div>
  );
}
