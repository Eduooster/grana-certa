
import { useState } from "react";
import { Pressable, Text, View } from "react-native";
import Feather from "@expo/vector-icons/Feather";
import { colors } from "@/constants/colors";


export type CreditCardInvoice = {
  id: string;
  cardName: string;
  amount: number;
  dueDate: string;
  dueDateLabel: string;
  status: "OPEN" | "PAID";
};

type CreditCardInvoicesProps = {
  invoices: CreditCardInvoice[];
  onInvoicePress?: (invoice: CreditCardInvoice) => void;
};

const currencyFormatter = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
});

export function CreditCardInvoices({
  invoices,
  onInvoicePress,
}: CreditCardInvoicesProps) {
  const [expanded, setExpanded] = useState(false);

  const openInvoices = invoices.filter(
    (invoice) => invoice.status === "OPEN"
  );

  const totalAmount = openInvoices.reduce(
    (total, invoice) => total + invoice.amount,
    0
  );

  const nextInvoice = [...openInvoices].sort((a, b) =>
    a.dueDate.localeCompare(b.dueDate)
  )[0];

  return (
    <View className="overflow-hidden rounded-[22px] bg-appBackground">
      <Pressable
        accessibilityRole="button"
        accessibilityState={{ expanded }}
        onPress={() => setExpanded((current) => !current)}
        className="p-4"
      >
        <View className="flex-row items-center">
          <View className="mr-3 h-10 w-10 items-center justify-center rounded-xl bg-white">
            <Feather
              name="credit-card"
              size={18}
              color={colors.primary}
            />
          </View>

          <View className="flex-1">
            <Text className="text-sm font-bold text-textPrimary">
              Faturas de cartões
            </Text>

            <Text className="mt-1 text-xs text-textSecondary">
              {openInvoices.length}{" "}
              {openInvoices.length === 1
                ? "fatura em aberto"
                : "faturas em aberto"}
            </Text>
          </View>

          <Feather
            name={expanded ? "chevron-up" : "chevron-down"}
            size={20}
            color={colors.primary}
          />
        </View>

        <Text className="mt-4 text-2xl font-bold tracking-tight text-textPrimary">
          {currencyFormatter.format(totalAmount)}
        </Text>

        {nextInvoice && (
          <View className="mt-2 flex-row items-center">
            <Feather
              name="calendar"
              size={13}
              color={colors.primary}
            />

            <Text className="ml-2 text-xs text-textSecondary">
              Próximo vencimento: {nextInvoice.dueDateLabel}
            </Text>
          </View>
        )}
      </Pressable>

      {expanded && (
        <View className="px-4 pb-2">
          <View className="mb-2 h-px bg-appBorder" />

          {openInvoices.map((invoice, index) => (
            <Pressable
              key={invoice.id}
              accessibilityRole="button"
              onPress={() => onInvoicePress?.(invoice)}
              className={`flex-row items-center py-3 ${
                index < openInvoices.length - 1
                  ? "border-b border-appBorder"
                  : ""
              }`}
            >
              <View className="mr-3 h-9 w-9 items-center justify-center rounded-lg bg-white">
                <Feather
                  name="credit-card"
                  size={16}
                  color={colors.primary}
                />
              </View>

              <View className="flex-1">
                <Text className="text-sm font-semibold text-textPrimary">
                  {invoice.cardName}
                </Text>

                <Text className="mt-1 text-xs text-textSecondary">
                  Vence em {invoice.dueDateLabel}
                </Text>
              </View>

              <View className="items-end">
                <Text className="text-sm font-bold text-textPrimary">
                  {currencyFormatter.format(invoice.amount)}
                </Text>

                <Feather
                  name="chevron-right"
                  size={15}
                  color={colors.primary}
                />
              </View>
            </Pressable>
          ))}

          {openInvoices.length === 0 && (
            <Text className="py-4 text-sm text-textSecondary">
              Você não possui faturas em aberto.
            </Text>
          )}
        </View>
      )}
    </View>
  );
}
